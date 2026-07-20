package com.saga.inventory.messaging;

import com.saga.common.events.InventoryFailedEvent;
import com.saga.common.events.InventoryReleasedEvent;
import com.saga.common.events.InventoryReservedEvent;
import com.saga.common.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishInventoryReserved(InventoryReservedEvent event) {
        log.info("Publishing InventoryReserved for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.INVENTORY_RESERVED, event.getOrderId(), event);
    }

    public void publishInventoryFailed(InventoryFailedEvent event) {
        log.info("Publishing InventoryFailed for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.INVENTORY_FAILED, event.getOrderId(), event);
    }

    public void publishInventoryReleased(InventoryReleasedEvent event) {
        log.info("Publishing InventoryReleased for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.INVENTORY_RELEASED, event.getOrderId(), event);
    }
}
