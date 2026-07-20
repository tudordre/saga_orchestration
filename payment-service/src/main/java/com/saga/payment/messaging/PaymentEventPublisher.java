package com.saga.payment.messaging;

import com.saga.common.events.PaymentCompletedEvent;
import com.saga.common.events.PaymentFailedEvent;
import com.saga.common.events.PaymentRefundedEvent;
import com.saga.common.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPaymentCompleted(PaymentCompletedEvent event) {
        log.info("Publishing PaymentCompleted for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.PAYMENT_COMPLETED, event.getOrderId(), event);
    }

    public void publishPaymentFailed(PaymentFailedEvent event) {
        log.info("Publishing PaymentFailed for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.PAYMENT_FAILED, event.getOrderId(), event);
    }

    public void publishPaymentRefunded(PaymentRefundedEvent event) {
        log.info("Publishing PaymentRefunded for orderId={}", event.getOrderId());
        kafkaTemplate.send(KafkaTopics.PAYMENT_REFUNDED, event.getOrderId(), event);
    }
}
