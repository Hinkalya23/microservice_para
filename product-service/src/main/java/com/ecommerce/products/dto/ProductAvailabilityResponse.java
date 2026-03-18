package com.ecommerce.products.dto;

public record ProductAvailabilityResponse(Long productId, boolean available, Integer currentStock) {
}
