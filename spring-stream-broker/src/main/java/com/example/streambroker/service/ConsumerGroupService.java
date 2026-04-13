package com.example.streambroker.service;

import com.example.streambroker.api.dto.JoinGroupRequest;
import com.example.streambroker.api.dto.JoinGroupResponse;
import com.example.streambroker.api.dto.LagEntry;
import com.example.streambroker.api.dto.LagResponse;
import com.example.streambroker.core.TopicPartition;
import com.example.streambroker.core.TopicState;
import com.example.streambroker.exception.PartitionNotAssignedException;
import com.example.streambroker.group.GroupState;
import com.example.streambroker.offset.OffsetStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConsumerGroupService {
    private final Map<String, GroupState> groups = new ConcurrentHashMap<>();
    private final OffsetStore offsetStore;

    public ConsumerGroupService(OffsetStore offsetStore) {
        this.offsetStore = offsetStore;
    }

    public JoinGroupResponse join(JoinGroupRequest request, TopicRegistry topicRegistry) {
        GroupState state = groups.computeIfAbsent(request.groupId(), GroupState::new);
        state.upsertMember(
                request.consumerId(),
                Set.copyOf(request.topics()),
                request.sessionTimeoutMs(),
                request.autoCommit() != null && request.autoCommit()
        );
        state.rebalance(topicRegistry);
        return state.buildResponseFor(request.consumerId());
    }

    public void heartbeat(String groupId, String consumerId) {
        GroupState state = groups.get(groupId);
        if (state == null) {
            throw new IllegalArgumentException("Group not found: " + groupId);
        }
        state.heartbeat(consumerId);
    }

    public void assertOwnership(String groupId, String consumerId, String topic, int partition) {
        GroupState state = groups.get(groupId);
        if (state == null || !state.owns(consumerId, topic, partition)) {
            throw new PartitionNotAssignedException(
                    "Partition " + topic + "-" + partition + " is not assigned to consumer " + consumerId + " in group " + groupId
            );
        }
    }

    public boolean isAutoCommit(String groupId, String consumerId) {
        GroupState state = groups.get(groupId);
        if (state == null) {
            throw new IllegalArgumentException("Group not found: " + groupId);
        }
        return state.isAutoCommit(consumerId);
    }

    public void cleanupExpiredMembers(TopicRegistry topicRegistry) {
        long now = System.currentTimeMillis();
        for (GroupState groupState : groups.values()) {
            boolean changed = groupState.removeExpiredMembers(now);
            if (changed) {
                groupState.rebalance(topicRegistry);
            }
        }
    }

    public LagResponse groupLag(String groupId, TopicRegistry topicRegistry) {
        GroupState state = groups.get(groupId);
        if (state == null) {
            throw new IllegalArgumentException("Group not found: " + groupId);
        }

        List<LagEntry> entries = new ArrayList<>();
        for (Map.Entry<TopicPartition, String> assignment : state.snapshotAssignments().entrySet()) {
            TopicPartition tp = assignment.getKey();
            TopicState topicState = topicRegistry.getTopic(tp.topic());
            long endOffset = topicState.getPartition(tp.partition()).endOffset();
            long committed = offsetStore.getCommittedOffset(groupId, tp.topic(), tp.partition()).orElse(-1L);
            long lag = Math.max(0, endOffset - (committed + 1));
            entries.add(new LagEntry(tp.topic(), tp.partition(), committed, endOffset, lag));
        }
        entries.sort((a, b) -> {
            int cmp = a.topic().compareTo(b.topic());
            if (cmp != 0) {
                return cmp;
            }
            return Integer.compare(a.partition(), b.partition());
        });
        return new LagResponse(groupId, entries);
    }

    public int groupCount() {
        return groups.size();
    }
}
