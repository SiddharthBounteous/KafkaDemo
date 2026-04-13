package com.example.streambroker.api.dto;

public record TopicDescriptionResponse(
        String name,
        int partitionCount,
        long retentionMs,
        long retentionBytes,
        int segmentBytes,
        long bytesInMemory
) {}
