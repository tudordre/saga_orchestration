package com.saga.orchestrator.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saga.common.commands.CancelOrderCommand;
import com.saga.common.commands.CompleteOrderCommand;
import com.saga.common.commands.CreateShippingCommand;
import com.saga.common.commands.ProcessPaymentCommand;
import com.saga.common.commands.RefundPaymentCommand;
import com.saga.common.commands.ReleaseInventoryCommand;
import com.saga.common.commands.ReserveInventoryCommand;
import com.saga.common.events.InventoryFailedEvent;
import com.saga.common.events.InventoryReleasedEvent;
import com.saga.common.events.InventoryReservedEvent;
import com.saga.common.events.OrderCreatedEvent;
import com.saga.common.events.PaymentCompletedEvent;
import com.saga.common.events.PaymentFailedEvent;
import com.saga.common.events.PaymentRefundedEvent;
import com.saga.common.events.ShippingCreatedEvent;
import com.saga.common.events.ShippingFailedEvent;
import com.saga.common.json.JsonMappers;
import com.saga.orchestrator.domain.SagaContext;
import com.saga.orchestrator.domain.SagaInstance;
import com.saga.orchestrator.domain.SagaStatus;
import com.saga.orchestrator.domain.SagaStep;
import com.saga.orchestrator.messaging.OrchestratorCommandPublisher;
import com.saga.orchestrator.repository.SagaInstanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class SagaOrchestrationService {

    private final SagaInstanceRepository sagaInstanceRepository;
    private final OrchestratorCommandPublisher commandPublisher;
    private final ObjectMapper objectMapper = JsonMappers.create();

    @Transactional
    public void startSaga(OrderCreatedEvent event) {
        if (sagaInstanceRepository.findByOrderId(event.getOrderId()).isPresent()) {
            log.info("Saga already exists for orderId={}", event.getOrderId());
            return;
        }

        SagaContext context = SagaContext.builder()
                .customerId(event.getCustomerId())
                .totalAmount(event.getTotalAmount())
                .items(event.getItems())
                .build();

        Instant now = Instant.now();
        SagaInstance saga = SagaInstance.builder()
                .orderId(event.getOrderId())
                .status(SagaStatus.PAYMENT_PENDING)
                .currentStep(SagaStep.PAYMENT)
                .simulateFailureStep(event.getSimulateFailureStep())
                .contextJson(toJson(context))
                .createdAt(now)
                .updatedAt(now)
                .build();
        sagaInstanceRepository.save(saga);

        commandPublisher.processPayment(ProcessPaymentCommand.of(
                event.getOrderId(),
                event.getTotalAmount(),
                event.getItems(),
                event.getSimulateFailureStep()));
    }

    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        SagaInstance saga = requireSaga(event.getOrderId());
        if (saga.getStatus() != SagaStatus.PAYMENT_PENDING) {
            return;
        }
        SagaContext context = fromJson(saga.getContextJson());
        context.setPaymentId(event.getPaymentId());
        saga.setContextJson(toJson(context));
        saga.setStatus(SagaStatus.INVENTORY_PENDING);
        saga.setCurrentStep(SagaStep.INVENTORY);
        saga.setUpdatedAt(Instant.now());
        sagaInstanceRepository.save(saga);

        commandPublisher.reserveInventory(ReserveInventoryCommand.of(
                event.getOrderId(),
                event.getItems() != null ? event.getItems() : context.getItems(),
                saga.getSimulateFailureStep()));
    }

    @Transactional
    public void onPaymentFailed(PaymentFailedEvent event) {
        SagaInstance saga = requireSaga(event.getOrderId());
        if (saga.getStatus() != SagaStatus.PAYMENT_PENDING) {
            return;
        }
        SagaContext context = fromJson(saga.getContextJson());
        context.setFailureReason(event.getReason());
        failAndCancel(saga, context, event.getReason());
    }

    @Transactional
    public void onInventoryReserved(InventoryReservedEvent event) {
        SagaInstance saga = requireSaga(event.getOrderId());
        if (saga.getStatus() != SagaStatus.INVENTORY_PENDING) {
            return;
        }
        SagaContext context = fromJson(saga.getContextJson());
        context.setReservationId(event.getReservationId());
        saga.setContextJson(toJson(context));
        saga.setStatus(SagaStatus.SHIPPING_PENDING);
        saga.setCurrentStep(SagaStep.SHIPPING);
        saga.setUpdatedAt(Instant.now());
        sagaInstanceRepository.save(saga);

        commandPublisher.createShipping(CreateShippingCommand.of(
                event.getOrderId(), saga.getSimulateFailureStep()));
    }

    @Transactional
    public void onInventoryFailed(InventoryFailedEvent event) {
        SagaInstance saga = requireSaga(event.getOrderId());
        if (saga.getStatus() != SagaStatus.INVENTORY_PENDING) {
            return;
        }
        SagaContext context = fromJson(saga.getContextJson());
        context.setFailureReason(event.getReason());
        saga.setContextJson(toJson(context));
        saga.setStatus(SagaStatus.COMPENSATING);
        saga.setUpdatedAt(Instant.now());
        sagaInstanceRepository.save(saga);

        commandPublisher.refundPayment(RefundPaymentCommand.of(
                event.getOrderId(), "Inventory failed: " + event.getReason()));
    }

    @Transactional
    public void onShippingCreated(ShippingCreatedEvent event) {
        SagaInstance saga = requireSaga(event.getOrderId());
        if (saga.getStatus() != SagaStatus.SHIPPING_PENDING) {
            return;
        }
        saga.setStatus(SagaStatus.COMPLETED);
        saga.setCurrentStep(SagaStep.DONE);
        saga.setUpdatedAt(Instant.now());
        sagaInstanceRepository.save(saga);

        commandPublisher.completeOrder(CompleteOrderCommand.of(event.getOrderId()));
    }

    @Transactional
    public void onShippingFailed(ShippingFailedEvent event) {
        SagaInstance saga = requireSaga(event.getOrderId());
        if (saga.getStatus() != SagaStatus.SHIPPING_PENDING) {
            return;
        }
        SagaContext context = fromJson(saga.getContextJson());
        context.setFailureReason(event.getReason());
        saga.setContextJson(toJson(context));
        saga.setStatus(SagaStatus.COMPENSATING);
        saga.setUpdatedAt(Instant.now());
        sagaInstanceRepository.save(saga);

        commandPublisher.releaseInventory(ReleaseInventoryCommand.of(
                event.getOrderId(), "Shipping failed: " + event.getReason()));
    }

    @Transactional
    public void onInventoryReleased(InventoryReleasedEvent event) {
        SagaInstance saga = requireSaga(event.getOrderId());
        if (saga.getStatus() != SagaStatus.COMPENSATING) {
            return;
        }
        SagaContext context = fromJson(saga.getContextJson());
        commandPublisher.refundPayment(RefundPaymentCommand.of(
                event.getOrderId(),
                context.getFailureReason() != null ? context.getFailureReason() : event.getReason()));
    }

    @Transactional
    public void onPaymentRefunded(PaymentRefundedEvent event) {
        SagaInstance saga = requireSaga(event.getOrderId());
        if (saga.getStatus() != SagaStatus.COMPENSATING) {
            return;
        }
        SagaContext context = fromJson(saga.getContextJson());
        String reason = context.getFailureReason() != null ? context.getFailureReason() : event.getReason();
        failAndCancel(saga, context, reason);
    }

    private void failAndCancel(SagaInstance saga, SagaContext context, String reason) {
        context.setFailureReason(reason);
        saga.setContextJson(toJson(context));
        saga.setStatus(SagaStatus.FAILED);
        saga.setCurrentStep(SagaStep.DONE);
        saga.setUpdatedAt(Instant.now());
        sagaInstanceRepository.save(saga);
        commandPublisher.cancelOrder(CancelOrderCommand.of(saga.getOrderId(), reason));
    }

    private SagaInstance requireSaga(String orderId) {
        return sagaInstanceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalStateException("Saga not found for orderId=" + orderId));
    }

    private String toJson(SagaContext context) {
        try {
            return objectMapper.writeValueAsString(context);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize saga context", e);
        }
    }

    private SagaContext fromJson(String json) {
        try {
            return objectMapper.readValue(json, SagaContext.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize saga context", e);
        }
    }
}
