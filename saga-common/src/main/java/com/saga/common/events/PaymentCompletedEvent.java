package com.saga.common.events;

import com.saga.common.dto.OrderItemDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PaymentCompletedEvent extends BaseEvent {

    public static final String TYPE = "PaymentCompleted";

    private String paymentId;
    private BigDecimal amount;
    private List<OrderItemDto> items;
    private String simulateFailureStep;

    public static PaymentCompletedEvent of(String orderId, String paymentId, BigDecimal amount,
                                           List<OrderItemDto> items, String simulateFailureStep) {
        PaymentCompletedEvent event = PaymentCompletedEvent.builder()
                .paymentId(paymentId)
                .amount(amount)
                .items(items)
                .simulateFailureStep(simulateFailureStep)
                .build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
