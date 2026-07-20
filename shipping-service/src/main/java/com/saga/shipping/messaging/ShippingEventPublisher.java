package com.saga.shipping.messaging;

import com.saga.common.events.ShippingCreatedEvent;
import com.saga.common.events.ShippingFailedEvent;
import com.saga.common.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShippingEventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishShippingCreated(ShippingCreatedEvent event) {
        log.info("Publishing ShippingCreated for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.SHIPPING_CREATED, event.getOrderId(), event);
    }

    public void publishShippingFailed(ShippingFailedEvent event) {
        log.info("Publishing ShippingFailed for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.SHIPPING_FAILED, event.getOrderId(), event);
    }
}
