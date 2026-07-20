package com.saga.orchestrator.domain;

public enum SagaStatus {
    STARTED,
    PAYMENT_PENDING,
    INVENTORY_PENDING,
    SHIPPING_PENDING,
    COMPLETED,
    COMPENSATING,
    FAILED
}
