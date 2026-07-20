package com.saga.order.api.dto;

import com.saga.order.domain.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private String id;
    private String customerId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String simulateFailureStep;
    private Instant createdAt;
    private List<OrderItemResponse> items;
}
