package com.saga.payment.messaging;

import com.saga.common.commands.ProcessPaymentCommand;
import com.saga.common.commands.RefundPaymentCommand;
import com.saga.common.events.PaymentCompletedEvent;
import com.saga.common.events.PaymentFailedEvent;
import com.saga.common.events.PaymentRefundedEvent;
import com.saga.common.kafka.KafkaTopics;
import com.saga.payment.domain.Payment;
import com.saga.payment.domain.PaymentStatus;
import com.saga.payment.repository.PaymentRepository;
import com.saga.payment.service.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentCommandListener {
    private final PaymentRepository paymentRepository;
    private final PaymentEventPublisher paymentEventPublisher;
    private final IdempotencyService idempotencyService;

    @KafkaListener(topics = KafkaTopics.CMD_PAYMENT_PROCESS, groupId = "payment-service",
            properties = {"spring.json.value.default.type=com.saga.common.commands.ProcessPaymentCommand"})
    @Transactional
    public void onProcessPayment(ProcessPaymentCommand command) {
        if (idempotencyService.isProcessed(command.getEventId())) {
            return;
        }
        log.info("Processing payment for orderId={}", command.getOrderId());

        if (paymentRepository.findByOrderId(command.getOrderId()).isPresent()) {
            idempotencyService.markProcessed(command.getEventId());
            return;
        }

        Payment payment = Payment.create(command.getOrderId(), command.getAmount());

        if ("payment".equalsIgnoreCase(command.getSimulateFailureStep())) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            paymentEventPublisher.publishPaymentFailed(
                    PaymentFailedEvent.of(command.getOrderId(), "Simulated payment failure"));
            idempotencyService.markProcessed(command.getEventId());
            return;
        }

        payment.setStatus(PaymentStatus.COMPLETED);
        paymentRepository.save(payment);
        paymentEventPublisher.publishPaymentCompleted(PaymentCompletedEvent.of(
                command.getOrderId(),
                payment.getId(),
                payment.getAmount(),
                command.getItems(),
                command.getSimulateFailureStep()));
        idempotencyService.markProcessed(command.getEventId());
    }

    @KafkaListener(topics = KafkaTopics.CMD_PAYMENT_REFUND, groupId = "payment-service",
            properties = {"spring.json.value.default.type=com.saga.common.commands.RefundPaymentCommand"})
    @Transactional
    public void onRefundPayment(RefundPaymentCommand command) {
        if (idempotencyService.isProcessed(command.getEventId())) {
            return;
        }
        log.info("Refunding payment for orderId={}", command.getOrderId());
        Payment payment = paymentRepository.findByOrderId(command.getOrderId()).orElse(null);
        if (payment != null && payment.getStatus() == PaymentStatus.COMPLETED) {
            payment.setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
            paymentEventPublisher.publishPaymentRefunded(
                    PaymentRefundedEvent.of(command.getOrderId(), payment.getId(), command.getReason()));
        }
        idempotencyService.markProcessed(command.getEventId());
    }
}
