package com.saga.common.commands;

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
public class ReserveInventoryCommand extends BaseCommand {

    public static final String TYPE = "ReserveInventory";

    private List<OrderItemDto> items;
    private String simulateFailureStep;

    public static ReserveInventoryCommand of(String orderId, List<OrderItemDto> items, String simulateFailureStep) {
        ReserveInventoryCommand cmd = ReserveInventoryCommand.builder()
                .items(items)
                .simulateFailureStep(simulateFailureStep)
                .build();
        cmd.initDefaults(TYPE, orderId, orderId);
        return cmd;
    }
}
