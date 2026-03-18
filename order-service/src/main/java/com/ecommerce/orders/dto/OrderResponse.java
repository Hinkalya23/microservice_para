package com.ecommerce.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.ecommerce.orders.entity.OrderStatus;

public record OrderResponse(
        Long id,
        Long userId,
        Long productId,
        Integer quantity,
        BigDecimal totalPrice,
        OrderStatus status,
        Instant createdAt) {
}
