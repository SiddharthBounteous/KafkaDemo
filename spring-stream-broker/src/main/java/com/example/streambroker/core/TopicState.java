package com.example.streambroker.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class TopicState {
    private final TopicConfig config;
    private final List<PartitionRuntime> partitions;
    private final AtomicInteger roundRobinCounter = new AtomicInteger();

    public TopicState(TopicConfig config) {
        this.config = config;
        List<PartitionRuntime> created = new ArrayList<>();
        for (int i = 0; i < config.partitionCount(); i++) {
            created.add(new PartitionRuntime(config.name(), i, config.segmentBytes()));
        }
        this.partitions = Collections.unmodifiableList(created);
    }

    public PartitionRuntime resolvePartition(String key) {
        int partitionId;
        if (key != null && !key.isBlank()) {
            partitionId = Math.floorMod(key.hashCode(), config.partitionCount());
        } else {
            partitionId = Math.floorMod(roundRobinCounter.getAndIncrement(), config.partitionCount());
        }
        return partitions.get(partitionId);
    }

    public PartitionRuntime getPartition(int partitionId) {
        if (partitionId < 0 || partitionId >= partitions.size()) {
            throw new IllegalArgumentException("Invalid partition id: " + partitionId);
        }
        return partitions.get(partitionId);
    }

    public TopicConfig config() {
        return config;
    }

    public List<PartitionRuntime> partitions() {
        return partitions;
    }

    public long totalBytesInMemory() {
        long total = 0;
        for (PartitionRuntime partition : partitions) {
            total += partition.totalBytesInMemory();
        }
        return total;
    }

    public Optional<PartitionRuntime> oldestPartitionWithEvictableSegment() {
        PartitionRuntime candidate = null;
        long oldest = Long.MAX_VALUE;
        for (PartitionRuntime partition : partitions) {
            var maybe = partition.oldestImmutableSegmentCreatedAt();
            if (maybe.isPresent() && maybe.getAsLong() < oldest) {
                oldest = maybe.getAsLong();
                candidate = partition;
            }
        }
        return Optional.ofNullable(candidate);
    }
}
