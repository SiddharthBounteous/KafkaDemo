package com.example.streambroker.api.dto;

public record CommitResponse(
        String groupId,
        String topic,
        int partition,
        long offset,
        String status
) {}
