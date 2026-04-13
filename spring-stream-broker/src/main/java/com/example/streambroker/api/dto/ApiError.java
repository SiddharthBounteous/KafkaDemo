package com.example.streambroker.api.dto;

import java.util.Map;

public record ApiError(
        String error,
        String message,
        Map<String, Object> details
) {
    public static ApiError of(String error, String message) {
        return new ApiError(error, message, Map.of());
    }
}
