package com.ecommerce.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationCreateRequest(
        @NotNull Long orderId,
        @NotNull Long userId,
        @NotBlank String message) {
}
