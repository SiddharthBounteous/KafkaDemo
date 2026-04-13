package com.example.streambroker.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record JoinGroupRequest(
        @NotBlank String groupId,
        @NotBlank String consumerId,
        @NotEmpty List<String> topics,
        @Positive int sessionTimeoutMs,
        Boolean autoCommit
) {}
