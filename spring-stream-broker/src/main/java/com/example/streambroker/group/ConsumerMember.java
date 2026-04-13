package com.example.streambroker.group;

import java.util.Set;

public class ConsumerMember {
    private final String consumerId;
    private final Set<String> topics;
    private final int sessionTimeoutMs;
    private final boolean autoCommit;
    private long heartbeatDeadlineMs;

    public ConsumerMember(String consumerId, Set<String> topics, int sessionTimeoutMs, boolean autoCommit) {
        this.consumerId = consumerId;
        this.topics = Set.copyOf(topics);
        this.sessionTimeoutMs = sessionTimeoutMs;
        this.autoCommit = autoCommit;
        heartbeat();
    }

    public void heartbeat() {
        this.heartbeatDeadlineMs = System.currentTimeMillis() + sessionTimeoutMs;
    }

    public boolean isExpired(long now) {
        return now > heartbeatDeadlineMs;
    }

    public String consumerId() {
        return consumerId;
    }

    public Set<String> topics() {
        return topics;
    }

    public boolean autoCommit() {
        return autoCommit;
    }
}
