package com.saga.order.client;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ProductClient {
    private final RestClient restClient;

    public ProductClient(@Value("${product.service.url}") String productServiceUrl) {
        this.restClient = RestClient.builder().baseUrl(productServiceUrl).build();
    }

    public List<ProductDto> getProducts() {
        ProductDto[] products = restClient.get().uri("/api/products").retrieve().body(ProductDto[].class);
        return products == null ? List.of() : List.of(products);
    }

    @Data
    public static class ProductDto {
        private Long id;
        private String name;
        private BigDecimal price;
        private Integer stockQuantity;
    }
}
