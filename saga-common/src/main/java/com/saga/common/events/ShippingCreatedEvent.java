package com.saga.common.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ShippingCreatedEvent extends BaseEvent {

    public static final String TYPE = "ShippingCreated";

    private String trackingId;

    public static ShippingCreatedEvent of(String orderId, String trackingId) {
        ShippingCreatedEvent event = ShippingCreatedEvent.builder().trackingId(trackingId).build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
