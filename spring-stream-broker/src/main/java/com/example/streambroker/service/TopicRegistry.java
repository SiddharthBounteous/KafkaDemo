package com.example.streambroker.service;

import com.example.streambroker.core.TopicConfig;
import com.example.streambroker.core.TopicState;
import com.example.streambroker.exception.TopicNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TopicRegistry {
    private final Map<String, TopicState> topics = new ConcurrentHashMap<>();

    public TopicState createTopic(TopicConfig config) {
        if (config.partitionCount() <= 0) {
            throw new IllegalArgumentException("Partition count must be positive");
        }
        TopicState state = new TopicState(config);
        TopicState existing = topics.putIfAbsent(config.name(), state);
        if (existing != null) {
            throw new IllegalArgumentException("Topic already exists: " + config.name());
        }
        return state;
    }

    public TopicState getTopic(String topicName) {
        TopicState state = topics.get(topicName);
        if (state == null) {
            throw new TopicNotFoundException("Topic not found: " + topicName);
        }
        return state;
    }

    public void deleteTopic(String topicName) {
        if (topics.remove(topicName) == null) {
            throw new TopicNotFoundException("Topic not found: " + topicName);
        }
    }

    public Collection<TopicState> allTopics() {
        return topics.values();
    }

    public int topicCount() {
        return topics.size();
    }

    public int totalPartitionCount() {
        return topics.values().stream().mapToInt(state -> state.config().partitionCount()).sum();
    }
}
