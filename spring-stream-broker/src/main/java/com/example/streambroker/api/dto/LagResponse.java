package com.example.streambroker.api.dto;

import java.util.List;

public record LagResponse(
        String groupId,
        List<LagEntry> lag
) {}
