package com.saga.common.events;

import com.saga.common.dto.OrderItemDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InventoryReservedEvent extends BaseEvent {

    public static final String TYPE = "InventoryReserved";

    private String reservationId;
    private List<OrderItemDto> items;
    private String simulateFailureStep;

    public static InventoryReservedEvent of(String orderId, String reservationId, List<OrderItemDto> items,
                                            String simulateFailureStep) {
        InventoryReservedEvent event = InventoryReservedEvent.builder()
                .reservationId(reservationId)
                .items(items)
                .simulateFailureStep(simulateFailureStep)
                .build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
