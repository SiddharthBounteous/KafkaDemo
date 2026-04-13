package com.example.streambroker.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FetchRequest(
        @NotBlank String groupId,
        @NotBlank String consumerId,
        @NotBlank String topic,
        @Min(0) int partition,
        @NotNull StartOffsetType startType,
        Long absoluteOffset,
        @Positive Integer maxRecords,
        @Positive Integer maxBytes
) {}
