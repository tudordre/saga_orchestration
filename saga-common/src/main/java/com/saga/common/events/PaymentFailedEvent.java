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
public class PaymentFailedEvent extends BaseEvent {

    public static final String TYPE = "PaymentFailed";

    private String reason;

    public static PaymentFailedEvent of(String orderId, String reason) {
        PaymentFailedEvent event = PaymentFailedEvent.builder().reason(reason).build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
