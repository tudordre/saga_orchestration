package com.saga.order.messaging;

import com.saga.common.commands.CancelOrderCommand;
import com.saga.common.commands.CompleteOrderCommand;
import com.saga.common.kafka.KafkaTopics;
import com.saga.order.domain.Order;
import com.saga.order.domain.OrderStatus;
import com.saga.order.repository.OrderRepository;
import com.saga.order.service.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCommandListener {
    private final OrderRepository orderRepository;
    private final IdempotencyService idempotencyService;

    @KafkaListener(topics = KafkaTopics.CMD_ORDER_COMPLETE, groupId = "order-service",
            properties = {"spring.json.value.default.type=com.saga.common.commands.CompleteOrderCommand"})
    @Transactional
    public void onCompleteOrder(CompleteOrderCommand command) {
        if (idempotencyService.isProcessed(command.getEventId())) {
            return;
        }
        log.info("Completing orderId={}", command.getOrderId());
        Order order = orderRepository.findById(command.getOrderId())
                .orElseThrow(() -> new IllegalStateException("Order not found: " + command.getOrderId()));
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);
        }
        idempotencyService.markProcessed(command.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.CMD_ORDER_CANCEL, groupId = "order-service",
            properties = {"spring.json.value.default.type=com.saga.common.commands.CancelOrderCommand"})
    @Transactional
    public void onCancelOrder(CancelOrderCommand command) {
        if (idempotencyService.isProcessed(command.getEventId())) {
            return;
        }
        log.info("Cancelling orderId={} reason={}", command.getOrderId(), command.getReason());
        orderRepository.findById(command.getOrderId()).ifPresent(order -> {
            if (order.getStatus() == OrderStatus.PENDING) {
                order.setStatus(OrderStatus.CANCELLED);
                orderRepository.save(order);
            }
        });
        idempotencyService.markProcessed(command.getEventId());
    }
}
