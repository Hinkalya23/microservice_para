package com.ecommerce.notifications.dto;

import java.time.Instant;

public record NotificationResponse(Long id, Long orderId, Long userId, String message, Instant createdAt) {
}
