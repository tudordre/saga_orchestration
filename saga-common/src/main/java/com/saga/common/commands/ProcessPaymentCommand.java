package com.saga.common.commands;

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
public class ProcessPaymentCommand extends BaseCommand {

    public static final String TYPE = "ProcessPayment";

    private BigDecimal amount;
    private List<OrderItemDto> items;
    private String simulateFailureStep;

    public static ProcessPaymentCommand of(String orderId, BigDecimal amount, List<OrderItemDto> items,
                                           String simulateFailureStep) {
        ProcessPaymentCommand cmd = ProcessPaymentCommand.builder()
                .amount(amount)
                .items(items)
                .simulateFailureStep(simulateFailureStep)
                .build();
        cmd.initDefaults(TYPE, orderId, orderId);
        return cmd;
    }
}
