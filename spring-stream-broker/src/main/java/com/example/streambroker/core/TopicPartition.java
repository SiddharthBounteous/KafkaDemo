package com.example.streambroker.core;

public record TopicPartition(
        String topic,
        int partition
) {}
