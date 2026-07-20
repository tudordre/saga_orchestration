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
public class ShippingFailedEvent extends BaseEvent {

    public static final String TYPE = "ShippingFailed";

    private String reason;

    public static ShippingFailedEvent of(String orderId, String reason) {
        ShippingFailedEvent event = ShippingFailedEvent.builder().reason(reason).build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
