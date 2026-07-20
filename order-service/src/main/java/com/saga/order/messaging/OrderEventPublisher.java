package com.saga.order.messaging;

import com.saga.common.events.OrderCreatedEvent;
import com.saga.common.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishOrderCreated(OrderCreatedEvent event) {
        log.info("Publishing OrderCreated for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.ORDER_CREATED, event.getOrderId(), event);
    }
}
