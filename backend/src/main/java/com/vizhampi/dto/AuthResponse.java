package com.vizhampi.dto;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    String username,
    String email,
    String userType
) {
}
