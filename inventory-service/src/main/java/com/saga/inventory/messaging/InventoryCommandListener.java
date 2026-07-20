package com.saga.inventory.messaging;

import com.saga.common.commands.ReleaseInventoryCommand;
import com.saga.common.commands.ReserveInventoryCommand;
import com.saga.common.dto.OrderItemDto;
import com.saga.common.events.InventoryFailedEvent;
import com.saga.common.events.InventoryReleasedEvent;
import com.saga.common.events.InventoryReservedEvent;
import com.saga.common.kafka.KafkaTopics;
import com.saga.inventory.domain.ProductStock;
import com.saga.inventory.domain.Reservation;
import com.saga.inventory.domain.ReservationStatus;
import com.saga.inventory.repository.ProductStockRepository;
import com.saga.inventory.repository.ReservationRepository;
import com.saga.inventory.service.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryCommandListener {
    private final ReservationRepository reservationRepository;
    private final ProductStockRepository productStockRepository;
    private final InventoryEventPublisher inventoryEventPublisher;
    private final IdempotencyService idempotencyService;

    @KafkaListener(topics = KafkaTopics.CMD_INVENTORY_RESERVE, groupId = "inventory-service",
            properties = {"spring.json.value.default.type=com.saga.common.commands.ReserveInventoryCommand"})
    @Transactional
    public void onReserveInventory(ReserveInventoryCommand command) {
        if (idempotencyService.isProcessed(command.getEventId())) {
            return;
        }
        log.info("Reserving inventory for orderId={}", command.getOrderId());

        if (reservationRepository.existsByOrderId(command.getOrderId())) {
            idempotencyService.markProcessed(command.getEventId());
            return;
        }

        List<OrderItemDto> items = command.getItems();
        if (items == null || items.isEmpty()) {
            inventoryEventPublisher.publishInventoryFailed(
                    InventoryFailedEvent.of(command.getOrderId(), "No order items in reserve command"));
            idempotencyService.markProcessed(command.getEventId());
            return;
        }

        if ("inventory".equalsIgnoreCase(command.getSimulateFailureStep())) {
            inventoryEventPublisher.publishInventoryFailed(
                    InventoryFailedEvent.of(command.getOrderId(), "Simulated inventory failure"));
            idempotencyService.markProcessed(command.getEventId());
            return;
        }

        // Validate all stock first to avoid partial decrement
        for (OrderItemDto item : items) {
            ProductStock stock = productStockRepository.findByProductIdForUpdate(item.getProductId()).orElse(null);
            if (stock == null || stock.getQuantity() < item.getQuantity()) {
                inventoryEventPublisher.publishInventoryFailed(
                        InventoryFailedEvent.of(command.getOrderId(),
                                "Insufficient stock for product " + item.getProductId()));
                idempotencyService.markProcessed(command.getEventId());
                return;
            }
        }

        List<Reservation> reservations = new ArrayList<>();
        for (OrderItemDto item : items) {
            ProductStock stock = productStockRepository.findByProductIdForUpdate(item.getProductId()).orElseThrow();
            stock.setQuantity(stock.getQuantity() - item.getQuantity());
            productStockRepository.save(stock);
            reservations.add(Reservation.builder()
                    .orderId(command.getOrderId())
                    .productId(item.getProductId())
                    .quantity(item.getQuantity())
                    .status(ReservationStatus.RESERVED)
                    .build());
        }

        reservationRepository.saveAll(reservations);
        String reservationId = reservations.getFirst().getId().toString();
        inventoryEventPublisher.publishInventoryReserved(InventoryReservedEvent.of(
                command.getOrderId(), reservationId, items, command.getSimulateFailureStep()));
        idempotencyService.markProcessed(command.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.CMD_INVENTORY_RELEASE, groupId = "inventory-service",
            properties = {"spring.json.value.default.type=com.saga.common.commands.ReleaseInventoryCommand"})
    @Transactional
    public void onReleaseInventory(ReleaseInventoryCommand command) {
        if (idempotencyService.isProcessed(command.getEventId())) {
            return;
        }
        log.info("Releasing inventory for orderId={}", command.getOrderId());
        List<Reservation> reservations = reservationRepository.findAllByOrderId(command.getOrderId());

        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.RESERVED) {
                ProductStock stock = productStockRepository.findByProductIdForUpdate(reservation.getProductId())
                        .orElseThrow();
                stock.setQuantity(stock.getQuantity() + reservation.getQuantity());
                productStockRepository.save(stock);
                reservation.setStatus(ReservationStatus.RELEASED);
            }
        }
        if (!reservations.isEmpty()) {
            reservationRepository.saveAll(reservations);
        }

        String reservationId = reservations.isEmpty() ? null : reservations.getFirst().getId().toString();
        inventoryEventPublisher.publishInventoryReleased(
                InventoryReleasedEvent.of(command.getOrderId(), reservationId, command.getReason()));
        idempotencyService.markProcessed(command.getEventId());
    }
}
