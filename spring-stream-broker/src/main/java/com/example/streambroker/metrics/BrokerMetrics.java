package com.example.streambroker.metrics;

import com.example.streambroker.service.ConsumerGroupService;
import com.example.streambroker.service.MemoryManager;
import com.example.streambroker.service.TopicRegistry;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class BrokerMetrics {
    private final Counter publishRequests;
    private final Counter publishedRecords;
    private final Counter fetchRequests;
    private final Counter fetchedRecords;
    private final Counter retentionEvictions;
    private final Counter retentionBytesEvicted;

    public BrokerMetrics(MeterRegistry registry,
                         TopicRegistry topicRegistry,
                         MemoryManager memoryManager,
                         ConsumerGroupService consumerGroupService) {
        this.publishRequests = Counter.builder("streambroker.publish.requests").register(registry);
        this.publishedRecords = Counter.builder("streambroker.publish.records").register(registry);
        this.fetchRequests = Counter.builder("streambroker.fetch.requests").register(registry);
        this.fetchedRecords = Counter.builder("streambroker.fetch.records").register(registry);
        this.retentionEvictions = Counter.builder("streambroker.retention.evictions").register(registry);
        this.retentionBytesEvicted = Counter.builder("streambroker.retention.bytes.evicted").register(registry);

        Gauge.builder("streambroker.topics", topicRegistry, TopicRegistry::topicCount).register(registry);
        Gauge.builder("streambroker.partitions", topicRegistry, TopicRegistry::totalPartitionCount).register(registry);
        Gauge.builder("streambroker.groups", consumerGroupService, ConsumerGroupService::groupCount).register(registry);
        Gauge.builder("streambroker.memory.bytes", memoryManager, MemoryManager::currentBytes).register(registry);
    }

    public void recordPublish(int recordCount) {
        publishRequests.increment();
        publishedRecords.increment(recordCount);
    }

    public void recordFetch(int recordCount) {
        fetchRequests.increment();
        fetchedRecords.increment(recordCount);
    }

    public void recordRetentionEviction(long bytes) {
        retentionEvictions.increment();
        retentionBytesEvicted.increment(bytes);
    }
}
