package com.example.streambroker.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record PublishBatchItem(
        String key,
        @NotNull byte[] payload,
        Long timestamp,
        Map<String, String> headers
) {}
