package com.saga.common.commands;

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
public class CancelOrderCommand extends BaseCommand {

    public static final String TYPE = "CancelOrder";

    private String reason;

    public static CancelOrderCommand of(String orderId, String reason) {
        CancelOrderCommand cmd = CancelOrderCommand.builder().reason(reason).build();
        cmd.initDefaults(TYPE, orderId, orderId);
        return cmd;
    }
}
