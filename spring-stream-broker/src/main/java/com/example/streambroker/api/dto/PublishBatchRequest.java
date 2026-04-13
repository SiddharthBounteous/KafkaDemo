package com.example.streambroker.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PublishBatchRequest(
        @NotBlank String topic,
        @NotEmpty List<@Valid PublishBatchItem> events
) {}
