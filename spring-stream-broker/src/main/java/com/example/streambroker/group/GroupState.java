package com.example.streambroker.group;

import com.example.streambroker.api.dto.JoinGroupResponse;
import com.example.streambroker.api.dto.TopicPartitionAssignment;
import com.example.streambroker.core.TopicPartition;
import com.example.streambroker.core.TopicState;
import com.example.streambroker.service.TopicRegistry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class GroupState {
    private final String groupId;
    private long generation = 0;
    private final Map<String, ConsumerMember> members = new HashMap<>();
    private final Map<TopicPartition, String> assignments = new HashMap<>();

    public GroupState(String groupId) {
        this.groupId = groupId;
    }

    public synchronized void upsertMember(String consumerId, Set<String> topics, int sessionTimeoutMs, boolean autoCommit) {
        members.put(consumerId, new ConsumerMember(consumerId, topics, sessionTimeoutMs, autoCommit));
    }

    public synchronized void heartbeat(String consumerId) {
        ConsumerMember member = members.get(consumerId);
        if (member == null) {
            throw new IllegalArgumentException("Consumer not found in group: " + consumerId);
        }
        member.heartbeat();
    }

    public synchronized boolean removeExpiredMembers(long now) {
        return members.entrySet().removeIf(entry -> entry.getValue().isExpired(now));
    }

    public synchronized void rebalance(TopicRegistry topicRegistry) {
        assignments.clear();
        generation++;
        if (members.isEmpty()) {
            return;
        }

        Set<String> allTopics = new TreeSet<>();
        for (ConsumerMember member : members.values()) {
            allTopics.addAll(member.topics());
        }

        for (String topicName : allTopics) {
            if (topicRegistry == null) {
                continue;
            }
            TopicState topicState = topicRegistry.getTopic(topicName);
            List<ConsumerMember> eligible = new ArrayList<>();
            for (ConsumerMember member : members.values()) {
                if (member.topics().contains(topicName)) {
                    eligible.add(member);
                }
            }
            eligible.sort(Comparator.comparing(ConsumerMember::consumerId));
            if (eligible.isEmpty()) {
                continue;
            }

            for (int partition = 0; partition < topicState.config().partitionCount(); partition++) {
                ConsumerMember owner = eligible.get(partition % eligible.size());
                assignments.put(new TopicPartition(topicName, partition), owner.consumerId());
            }
        }
    }

    public synchronized boolean owns(String consumerId, String topic, int partition) {
        return consumerId.equals(assignments.get(new TopicPartition(topic, partition)));
    }

    public synchronized List<TopicPartition> assignmentsFor(String consumerId) {
        List<TopicPartition> out = new ArrayList<>();
        for (Map.Entry<TopicPartition, String> entry : assignments.entrySet()) {
            if (consumerId.equals(entry.getValue())) {
                out.add(entry.getKey());
            }
        }
        out.sort(Comparator.comparing(TopicPartition::topic).thenComparingInt(TopicPartition::partition));
        return out;
    }

    public synchronized boolean isAutoCommit(String consumerId) {
        ConsumerMember member = members.get(consumerId);
        if (member == null) {
            throw new IllegalArgumentException("Consumer not found in group: " + consumerId);
        }
        return member.autoCommit();
    }

    public synchronized JoinGroupResponse buildResponseFor(String consumerId) {
        List<TopicPartitionAssignment> out = assignmentsFor(consumerId).stream()
                .map(tp -> new TopicPartitionAssignment(tp.topic(), tp.partition()))
                .toList();
        return new JoinGroupResponse(groupId, generation, out);
    }

    public synchronized Map<TopicPartition, String> snapshotAssignments() {
        return Map.copyOf(assignments);
    }

    public synchronized Set<String> memberIds() {
        return new HashSet<>(members.keySet());
    }
}
