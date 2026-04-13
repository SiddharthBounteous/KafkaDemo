package com.example.streambroker.offset;

import com.example.streambroker.core.TopicPartition;

import java.util.Map;
import java.util.OptionalLong;

public interface OffsetStore {
    OptionalLong getCommittedOffset(String groupId, String topic, int partition);
    void commit(String groupId, String topic, int partition, long offset, String metadata);
    Map<TopicPartition, Long> getCommittedOffsets(String groupId);
}
