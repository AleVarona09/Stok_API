package com.stock_api.stok_api.auth;

public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresIn) {}