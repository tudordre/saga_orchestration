package com.saga.orchestrator.domain;

import com.saga.common.dto.OrderItemDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SagaContext {
    private String customerId;
    private BigDecimal totalAmount;
    private List<OrderItemDto> items;
    private String paymentId;
    private String reservationId;
    private String failureReason;
}
