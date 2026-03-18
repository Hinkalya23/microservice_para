package com.ecommerce.orders.dto;

public record ProductAvailabilityResponse(Long productId, boolean available, Integer currentStock) {
}
