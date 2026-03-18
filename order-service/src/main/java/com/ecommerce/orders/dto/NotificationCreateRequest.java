package com.ecommerce.orders.dto;

public record NotificationCreateRequest(Long orderId, Long userId, String message) {
}
