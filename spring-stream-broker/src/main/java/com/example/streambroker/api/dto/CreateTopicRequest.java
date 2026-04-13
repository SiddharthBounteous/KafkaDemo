package com.example.streambroker.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateTopicRequest(
        @NotBlank String name,
        @Min(1) int partitionCount,
        @Positive long retentionMs,
        @Positive long retentionBytes,
        @Positive int segmentBytes
) {}
