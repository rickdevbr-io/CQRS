package com.santander.cqrs.application.dto.response;

public record AuthResponse(
    String token,
    String type,
    Long userId,
    String fullName,
    String login
) {
    public AuthResponse(String token, Long userId, String fullName, String login) {
        this(token, "Bearer", userId, fullName, login);
    }
}
