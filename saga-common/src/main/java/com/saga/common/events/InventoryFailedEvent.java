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
public class InventoryFailedEvent extends BaseEvent {

    public static final String TYPE = "InventoryFailed";

    private String reason;

    public static InventoryFailedEvent of(String orderId, String reason) {
        InventoryFailedEvent event = InventoryFailedEvent.builder().reason(reason).build();
        event.initDefaults(TYPE, orderId, orderId);
        return event;
    }
}
