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
public class ReleaseInventoryCommand extends BaseCommand {

    public static final String TYPE = "ReleaseInventory";

    private String reason;

    public static ReleaseInventoryCommand of(String orderId, String reason) {
        ReleaseInventoryCommand cmd = ReleaseInventoryCommand.builder().reason(reason).build();
        cmd.initDefaults(TYPE, orderId, orderId);
        return cmd;
    }
}
