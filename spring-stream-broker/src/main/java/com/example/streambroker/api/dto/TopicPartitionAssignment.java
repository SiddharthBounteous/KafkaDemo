package com.example.streambroker.api.dto;

public record TopicPartitionAssignment(
        String topic,
        int partition
) {}
