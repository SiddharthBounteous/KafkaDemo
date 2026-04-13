package com.example.streambroker.api.dto;

import java.util.List;

public record PublishBatchResponse(
        String topic,
        List<AppendResponse> results
) {}
