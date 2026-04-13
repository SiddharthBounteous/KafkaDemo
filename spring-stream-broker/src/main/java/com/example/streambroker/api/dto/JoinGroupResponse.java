package com.example.streambroker.api.dto;

import java.util.List;

public record JoinGroupResponse(
        String groupId,
        long generation,
        List<TopicPartitionAssignment> assignments
) {}
