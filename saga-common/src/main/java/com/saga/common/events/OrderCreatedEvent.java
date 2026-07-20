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
public class OrderCreatedEvent extends BaseEvent {

    public static final String TYPE = "OrderCreated";

    private String customerId;
    private BigDecimal totalAmount;
    private List<OrderItemDto> items;
    private String simulateFailureStep;

    public static OrderCreatedEvent of(String orderId, String customerId, BigDecimal totalAmount,
                                         List<OrderItemDto> items, String simulateFailureStep) {
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .customerId(customerId)
                .totalAmount(totalAmount)
                .items(items)
                .simulateFailureStep(simulateFailureStep)
                .build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
