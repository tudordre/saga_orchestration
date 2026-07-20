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
public class PaymentRefundedEvent extends BaseEvent {

    public static final String TYPE = "PaymentRefunded";

    private String paymentId;
    private String reason;

    public static PaymentRefundedEvent of(String orderId, String paymentId, String reason) {
        PaymentRefundedEvent event = PaymentRefundedEvent.builder()
                .paymentId(paymentId)
                .reason(reason)
                .build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
