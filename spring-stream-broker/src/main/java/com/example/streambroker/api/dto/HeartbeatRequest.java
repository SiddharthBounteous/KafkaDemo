package com.example.streambroker.api.dto;

import jakarta.validation.constraints.NotBlank;

public record HeartbeatRequest(
        @NotBlank String groupId,
        @NotBlank String consumerId,
        Long generation
) {}
