package com.saga.common.commands;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CompleteOrderCommand extends BaseCommand {

    public static final String TYPE = "CompleteOrder";

    public static CompleteOrderCommand of(String orderId) {
        CompleteOrderCommand cmd = CompleteOrderCommand.builder().build();
        cmd.initDefaults(TYPE, orderId, orderId);
        return cmd;
    }
}
