package com.example.streambroker.retention;

import com.example.streambroker.core.PartitionRuntime;
import com.example.streambroker.core.TopicState;
import com.example.streambroker.metrics.BrokerMetrics;
import com.example.streambroker.service.MemoryManager;
import com.example.streambroker.service.TopicRegistry;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RetentionJob {
    private final TopicRegistry topicRegistry;
    private final MemoryManager memoryManager;
    private final BrokerMetrics brokerMetrics;

    public RetentionJob(TopicRegistry topicRegistry, MemoryManager memoryManager, BrokerMetrics brokerMetrics) {
        this.topicRegistry = topicRegistry;
        this.memoryManager = memoryManager;
        this.brokerMetrics = brokerMetrics;
    }

    @Scheduled(fixedDelayString = "${broker.retention-scan-interval-ms:1000}")
    public void evictExpiredSegments() {
        long now = System.currentTimeMillis();
        for (TopicState topic : topicRegistry.allTopics()) {
            long cutoff = now - topic.config().retentionMs();
            for (PartitionRuntime partition : topic.partitions()) {
                long evicted = partition.evictExpiredSegments(cutoff, memoryManager);
                if (evicted > 0) {
                    brokerMetrics.recordRetentionEviction(evicted);
                }
            }

            while (topic.totalBytesInMemory() > topic.config().retentionBytes()) {
                var candidate = topic.oldestPartitionWithEvictableSegment();
                if (candidate.isEmpty()) {
                    break;
                }
                long evicted = candidate.get().evictOldestImmutableSegment(memoryManager);
                if (evicted <= 0) {
                    break;
                }
                brokerMetrics.recordRetentionEviction(evicted);
            }
        }
    }
}
