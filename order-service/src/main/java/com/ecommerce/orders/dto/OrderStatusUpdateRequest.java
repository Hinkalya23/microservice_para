package com.ecommerce.orders.dto;

import com.ecommerce.orders.entity.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(@NotNull OrderStatus status) {
}
