package com.saga.orchestrator.messaging;

import com.saga.common.commands.CancelOrderCommand;
import com.saga.common.commands.CompleteOrderCommand;
import com.saga.common.commands.CreateShippingCommand;
import com.saga.common.commands.ProcessPaymentCommand;
import com.saga.common.commands.RefundPaymentCommand;
import com.saga.common.commands.ReleaseInventoryCommand;
import com.saga.common.commands.ReserveInventoryCommand;
import com.saga.common.kafka.KafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrchestratorCommandPublisher {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void processPayment(ProcessPaymentCommand command) {
        log.info("Sending ProcessPayment for orderId={}", command.getOrderId());
        kafkaTemplate.send(KafkaTopics.CMD_PAYMENT_PROCESS, command.getOrderId(), command);
    }

    public void refundPayment(RefundPaymentCommand command) {
        log.info("Sending RefundPayment for orderId={}", command.getOrderId());
        kafkaTemplate.send(KafkaTopics.CMD_PAYMENT_REFUND, command.getOrderId(), command);
    }

    public void reserveInventory(ReserveInventoryCommand command) {
        log.info("Sending ReserveInventory for orderId={}", command.getOrderId());
        kafkaTemplate.send(KafkaTopics.CMD_INVENTORY_RESERVE, command.getOrderId(), command);
    }

    public void releaseInventory(ReleaseInventoryCommand command) {
        log.info("Sending ReleaseInventory for orderId={}", command.getOrderId());
        kafkaTemplate.send(KafkaTopics.CMD_INVENTORY_RELEASE, command.getOrderId(), command);
    }

    public void createShipping(CreateShippingCommand command) {
        log.info("Sending CreateShipping for orderId={}", command.getOrderId());
        kafkaTemplate.send(KafkaTopics.CMD_SHIPPING_CREATE, command.getOrderId(), command);
    }

    public void completeOrder(CompleteOrderCommand command) {
        log.info("Sending CompleteOrder for orderId={}", command.getOrderId());
        kafkaTemplate.send(KafkaTopics.CMD_ORDER_COMPLETE, command.getOrderId(), command);
    }

    public void cancelOrder(CancelOrderCommand command) {
        log.info("Sending CancelOrder for orderId={}", command.getOrderId());
        kafkaTemplate.send(KafkaTopics.CMD_ORDER_CANCEL, command.getOrderId(), command);
    }
}
