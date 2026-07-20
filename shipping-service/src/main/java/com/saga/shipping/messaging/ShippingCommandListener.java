package com.saga.shipping.messaging;

import com.saga.common.commands.CreateShippingCommand;
import com.saga.common.events.ShippingCreatedEvent;
import com.saga.common.events.ShippingFailedEvent;
import com.saga.common.kafka.KafkaTopics;
import com.saga.shipping.domain.Shipment;
import com.saga.shipping.domain.ShipmentStatus;
import com.saga.shipping.repository.ShipmentRepository;
import com.saga.shipping.service.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShippingCommandListener {
    private final ShipmentRepository shipmentRepository;
    private final ShippingEventPublisher shippingEventPublisher;
    private final IdempotencyService idempotencyService;

    @KafkaListener(topics = KafkaTopics.CMD_SHIPPING_CREATE, groupId = "shipping-service",
            properties = {"spring.json.value.default.type=com.saga.common.commands.CreateShippingCommand"})
    @Transactional
    public void onCreateShipping(CreateShippingCommand command) {
        if (idempotencyService.isProcessed(command.getEventId())) {
            return;
        }
        log.info("Creating shipment for orderId={}", command.getOrderId());

        if (shipmentRepository.findByOrderId(command.getOrderId()).isPresent()) {
            idempotencyService.markProcessed(command.getEventId());
            return;
        }

        if ("shipping".equalsIgnoreCase(command.getSimulateFailureStep())) {
            shipmentRepository.save(Shipment.create(command.getOrderId(), null, ShipmentStatus.FAILED));
            shippingEventPublisher.publishShippingFailed(
                    ShippingFailedEvent.of(command.getOrderId(), "Simulated shipping failure"));
            idempotencyService.markProcessed(command.getEventId());
            return;
        }

        String trackingId = "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        shipmentRepository.save(Shipment.create(command.getOrderId(), trackingId, ShipmentStatus.CREATED));
        shippingEventPublisher.publishShippingCreated(
                ShippingCreatedEvent.of(command.getOrderId(), trackingId));
        idempotencyService.markProcessed(command.getEventId());
    }
}
