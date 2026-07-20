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
public class InventoryReleasedEvent extends BaseEvent {

    public static final String TYPE = "InventoryReleased";

    private String reservationId;
    private String reason;

    public static InventoryReleasedEvent of(String orderId, String reservationId, String reason) {
        InventoryReleasedEvent event = InventoryReleasedEvent.builder()
                .reservationId(reservationId)
                .reason(reason)
                .build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
