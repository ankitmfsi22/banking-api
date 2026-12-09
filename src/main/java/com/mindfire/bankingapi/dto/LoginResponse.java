package com.mindfire.bankingapi.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
