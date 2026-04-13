package com.example.streambroker.api.dto;

public record LagEntry(
        String topic,
        int partition,
        long committedOffset,
        long endOffset,
        long messagesBehind
) {}
