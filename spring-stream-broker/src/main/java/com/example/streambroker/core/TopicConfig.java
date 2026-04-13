package com.example.streambroker.core;

public record TopicConfig(
        String name,
        int partitionCount,
        long retentionMs,
        long retentionBytes,
        int segmentBytes,
        String cleanupPolicy
) {}
