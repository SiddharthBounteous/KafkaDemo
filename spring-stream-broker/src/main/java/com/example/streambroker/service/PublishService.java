package com.example.streambroker.service;

import com.example.streambroker.api.dto.AppendResponse;
import com.example.streambroker.api.dto.PublishBatchItem;
import com.example.streambroker.api.dto.PublishBatchRequest;
import com.example.streambroker.api.dto.PublishBatchResponse;
import com.example.streambroker.api.dto.PublishRequest;
import com.example.streambroker.core.EventRecord;
import com.example.streambroker.core.PartitionRuntime;
import com.example.streambroker.core.TopicState;
import com.example.streambroker.exception.BrokerOverloadedException;
import com.example.streambroker.metrics.BrokerMetrics;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class PublishService {
    private final TopicRegistry topicRegistry;
    private final MemoryManager memoryManager;
    private final BrokerMetrics brokerMetrics;

    public PublishService(TopicRegistry topicRegistry, MemoryManager memoryManager, BrokerMetrics brokerMetrics) {
        this.topicRegistry = topicRegistry;
        this.memoryManager = memoryManager;
        this.brokerMetrics = brokerMetrics;
    }

    public AppendResponse publish(PublishRequest request) {
        TopicState topicState = topicRegistry.getTopic(request.topic());
        PartitionRuntime partition = topicState.resolvePartition(request.key());
        if (memoryManager.isSoftLimitExceeded()) {
            throw new BrokerOverloadedException("Broker memory soft limit exceeded, retry shortly", 100);
        }
        EventRecord record = partition.append(
                request.key(),
                request.payload(),
                safeHeaders(request.headers()),
                request.timestamp() != null ? request.timestamp() : System.currentTimeMillis(),
                memoryManager
        );
        brokerMetrics.recordPublish(1);
        return new AppendResponse(request.topic(), partition.partitionId(), record.offset(), record.timestamp());
    }

    public PublishBatchResponse publishBatch(PublishBatchRequest request) {
        TopicState topicState = topicRegistry.getTopic(request.topic());
        List<AppendResponse> results = new ArrayList<>();
        for (PublishBatchItem event : request.events()) {
            PartitionRuntime partition = topicState.resolvePartition(event.key());
            EventRecord record = partition.append(
                    event.key(),
                    event.payload(),
                    safeHeaders(event.headers()),
                    event.timestamp() != null ? event.timestamp() : System.currentTimeMillis(),
                    memoryManager
            );
            results.add(new AppendResponse(request.topic(), partition.partitionId(), record.offset(), record.timestamp()));
        }
        brokerMetrics.recordPublish(results.size());
        return new PublishBatchResponse(request.topic(), results);
    }

    private Map<String, String> safeHeaders(Map<String, String> headers) {
        return headers == null ? Map.of() : headers;
    }
}
