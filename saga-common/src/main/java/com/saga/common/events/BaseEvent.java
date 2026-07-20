package com.saga.common.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseEvent {

    private String eventId;
    private String eventType;
    private String orderId;
    private String correlationId;
    private Instant timestamp;

    protected void initDefaults(String eventType, String orderId, String correlationId) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.orderId = orderId;
        this.correlationId = correlationId != null ? correlationId : orderId;
        this.timestamp = Instant.now();
    }
}
