package com.saga.shipping.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shipments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Shipment {
    @Id
    private String id;
    @Column(name = "order_id", nullable = false, unique = true)
    private String orderId;
    @Column(name = "tracking_id")
    private String trackingId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus status;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public static Shipment create(String orderId, String trackingId, ShipmentStatus status) {
        return Shipment.builder()
                .id(UUID.randomUUID().toString())
                .orderId(orderId)
                .trackingId(trackingId)
                .status(status)
                .createdAt(Instant.now())
                .build();
    }
}
