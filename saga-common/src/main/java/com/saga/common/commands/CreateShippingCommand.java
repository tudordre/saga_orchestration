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
public class CreateShippingCommand extends BaseCommand {

    public static final String TYPE = "CreateShipping";

    private String simulateFailureStep;

    public static CreateShippingCommand of(String orderId, String simulateFailureStep) {
        CreateShippingCommand cmd = CreateShippingCommand.builder()
                .simulateFailureStep(simulateFailureStep)
                .build();
        cmd.initDefaults(TYPE, orderId, orderId);
        return cmd;
    }
}
