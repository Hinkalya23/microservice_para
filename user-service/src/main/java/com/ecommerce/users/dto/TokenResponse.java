package com.ecommerce.users.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
