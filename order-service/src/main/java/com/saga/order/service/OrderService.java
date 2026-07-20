package com.saga.order.service;

import com.saga.common.dto.OrderItemDto;
import com.saga.common.events.OrderCreatedEvent;
import com.saga.order.api.dto.CreateOrderItemRequest;
import com.saga.order.api.dto.CreateOrderRequest;
import com.saga.order.api.dto.OrderItemResponse;
import com.saga.order.api.dto.OrderResponse;
import com.saga.order.client.ProductClient;
import com.saga.order.domain.Order;
import com.saga.order.domain.OrderItem;
import com.saga.order.messaging.OrderEventPublisher;
import com.saga.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderEventPublisher orderEventPublisher;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Map<Long, ProductClient.ProductDto> products = productClient.getProducts().stream()
                .collect(Collectors.toMap(ProductClient.ProductDto::getId, Function.identity()));

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CreateOrderItemRequest itemRequest : request.getItems()) {
            ProductClient.ProductDto product = products.get(itemRequest.getProductId());
            if (product == null) {
                throw new IllegalArgumentException("Product not found: " + itemRequest.getProductId());
            }
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            totalAmount = totalAmount.add(lineTotal);
            orderItems.add(OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .build());
        }

        Order order = Order.create(request.getCustomerId(), totalAmount, request.getSimulateFailureStep());
        orderItems.forEach(item -> item.setOrder(order));
        order.setItems(orderItems);
        orderRepository.save(order);

        List<OrderItemDto> eventItems = orderItems.stream()
                .map(item -> OrderItemDto.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .build())
                .toList();

        orderEventPublisher.publishOrderCreated(OrderCreatedEvent.of(
                order.getId(), order.getCustomerId(), order.getTotalAmount(),
                eventItems, order.getSimulateFailureStep()));

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .build())
                .toList();
        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .simulateFailureStep(order.getSimulateFailureStep())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}
