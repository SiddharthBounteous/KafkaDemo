package com.example.streambroker.api.dto;

public record AppendResponse(
        String topic,
        int partition,
        long offset,
        long timestamp
) {}
