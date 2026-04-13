package com.example.streambroker.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CommitRequest(
        @NotBlank String groupId,
        @NotBlank String consumerId,
        @NotBlank String topic,
        @Min(0) int partition,
        @Min(-1) long offset,
        String metadata
) {}
