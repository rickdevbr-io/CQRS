package com.santander.cqrs.application.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public record CommandResponse<T>(
    boolean success,
    String message,
    T data,
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime timestamp
) {
    public CommandResponse(boolean success, String message, T data) {
        this(success, message, data, LocalDateTime.now());
    }
    
    public static <T> CommandResponse<T> success(String message, T data) {
        return new CommandResponse<>(true, message, data);
    }
    
    public static <T> CommandResponse<T> success(String message) {
        return new CommandResponse<>(true, message, null);
    }
    
    public static <T> CommandResponse<T> error(String message) {
        return new CommandResponse<>(false, message, null);
    }
}
