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
public class RefundPaymentCommand extends BaseCommand {

    public static final String TYPE = "RefundPayment";

    private String reason;

    public static RefundPaymentCommand of(String orderId, String reason) {
        RefundPaymentCommand cmd = RefundPaymentCommand.builder().reason(reason).build();
        cmd.initDefaults(TYPE, orderId, orderId);
        return cmd;
    }
}
