package com.saga.orchestrator.messaging;

import com.saga.common.events.InventoryFailedEvent;
import com.saga.common.events.InventoryReleasedEvent;
import com.saga.common.events.InventoryReservedEvent;
import com.saga.common.events.OrderCreatedEvent;
import com.saga.common.events.PaymentCompletedEvent;
import com.saga.common.events.PaymentFailedEvent;
import com.saga.common.events.PaymentRefundedEvent;
import com.saga.common.events.ShippingCreatedEvent;
import com.saga.common.events.ShippingFailedEvent;
import com.saga.common.kafka.KafkaTopics;
import com.saga.orchestrator.service.IdempotencyService;
import com.saga.orchestrator.service.SagaOrchestrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaReplyListener {
    private final SagaOrchestrationService orchestrationService;
    private final IdempotencyService idempotencyService;

    @KafkaListener(topics = KafkaTopics.ORDER_CREATED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.OrderCreatedEvent"})
    public void onOrderCreated(OrderCreatedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        log.info("Starting saga for orderId={}", event.getOrderId());
        orchestrationService.startSaga(event);
        idempotencyService.markProcessed(event.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.PaymentCompletedEvent"})
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        orchestrationService.onPaymentCompleted(event);
        idempotencyService.markProcessed(event.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_FAILED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.PaymentFailedEvent"})
    public void onPaymentFailed(PaymentFailedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        orchestrationService.onPaymentFailed(event);
        idempotencyService.markProcessed(event.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_REFUNDED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.PaymentRefundedEvent"})
    public void onPaymentRefunded(PaymentRefundedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        orchestrationService.onPaymentRefunded(event);
        idempotencyService.markProcessed(event.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.INVENTORY_RESERVED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.InventoryReservedEvent"})
    public void onInventoryReserved(InventoryReservedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        orchestrationService.onInventoryReserved(event);
        idempotencyService.markProcessed(event.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.INVENTORY_FAILED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.InventoryFailedEvent"})
    public void onInventoryFailed(InventoryFailedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        orchestrationService.onInventoryFailed(event);
        idempotencyService.markProcessed(event.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.INVENTORY_RELEASED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.InventoryReleasedEvent"})
    public void onInventoryReleased(InventoryReleasedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        orchestrationService.onInventoryReleased(event);
        idempotencyService.markProcessed(event.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.SHIPPING_CREATED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.ShippingCreatedEvent"})
    public void onShippingCreated(ShippingCreatedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        orchestrationService.onShippingCreated(event);
        idempotencyService.markProcessed(event.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.SHIPPING_FAILED, groupId = "saga-orchestrator",
            properties = {"spring.json.value.default.type=com.saga.common.events.ShippingFailedEvent"})
    public void onShippingFailed(ShippingFailedEvent event) {
        if (idempotencyService.isProcessed(event.getEventId())) {
            return;
        }
        orchestrationService.onShippingFailed(event);
        idempotencyService.markProcessed(event.getEventId());
    }
}
