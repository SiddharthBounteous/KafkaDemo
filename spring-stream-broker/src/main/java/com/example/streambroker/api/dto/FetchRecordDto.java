package com.example.streambroker.api.dto;

import java.util.Map;

public record FetchRecordDto(
        long offset,
        long timestamp,
        String key,
        Map<String, String> headers,
        byte[] payload
) {}
