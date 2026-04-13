package com.example.streambroker.core;

import com.example.streambroker.exception.BrokerOverloadedException;
import com.example.streambroker.exception.OffsetOutOfRangeException;
import com.example.streambroker.service.MemoryManager;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class PartitionRuntime {
    private final String topic;
    private final int partitionId;
    private final int segmentBytes;
    private final AtomicLong nextOffset = new AtomicLong(0);
    private final Deque<Segment> segments = new ArrayDeque<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private Segment activeSegment;
    private volatile long minReadableOffset = 0;

    public PartitionRuntime(String topic, int partitionId, int segmentBytes) {
        this.topic = topic;
        this.partitionId = partitionId;
        this.segmentBytes = segmentBytes;
        this.activeSegment = new Segment(0, segmentBytes, System.currentTimeMillis());
        this.segments.addLast(activeSegment);
    }

    public EventRecord append(String key, byte[] payload, Map<String, String> headers, long timestamp, MemoryManager memoryManager) {
        Map<String, String> safeHeaders = headers == null ? Map.of() : headers;
        byte[] safePayload = payload == null ? new byte[0] : payload;
        int estimatedBytes = estimateBytes(key, safePayload, safeHeaders);

        if (!memoryManager.reserve(estimatedBytes)) {
            throw new BrokerOverloadedException("Broker memory hard limit reached", 250);
        }

        lock.writeLock().lock();
        try {
            if (!activeSegment.canFit(estimatedBytes) && !activeSegment.isEmpty()) {
                activeSegment = new Segment(nextOffset.get(), segmentBytes, System.currentTimeMillis());
                segments.addLast(activeSegment);
            }

            long offset = nextOffset.getAndIncrement();
            EventRecord record = new EventRecord(offset, timestamp, key, safeHeaders, safePayload, estimatedBytes);
            activeSegment.append(record);
            return record;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<EventRecord> read(long offset, int maxRecords, int maxBytes) {
        lock.readLock().lock();
        try {
            if (offset < minReadableOffset) {
                throw new OffsetOutOfRangeException(
                        "Requested offset " + offset + " is below min readable offset " + minReadableOffset,
                        minReadableOffset,
                        nextOffset.get()
                );
            }

            List<EventRecord> out = new ArrayList<>();
            int bytes = 0;
            boolean started = false;

            for (Segment segment : segments) {
                if (segment.lastOffset() < offset) {
                    continue;
                }
                started = true;
                for (EventRecord record : segment.records()) {
                    if (record.offset() < offset) {
                        continue;
                    }
                    if (out.size() >= maxRecords || bytes + record.approxSizeBytes() > maxBytes) {
                        return out;
                    }
                    out.add(record);
                    bytes += record.approxSizeBytes();
                }
            }

            return started ? out : Collections.emptyList();
        } finally {
            lock.readLock().unlock();
        }
    }

    public long endOffset() {
        return nextOffset.get();
    }

    public long minReadableOffset() {
        return minReadableOffset;
    }

    public long totalBytesInMemory() {
        lock.readLock().lock();
        try {
            long total = 0;
            for (Segment segment : segments) {
                total += segment.sizeBytes();
            }
            return total;
        } finally {
            lock.readLock().unlock();
        }
    }

    public long evictExpiredSegments(long cutoffTimestamp, MemoryManager memoryManager) {
        long bytesEvicted = 0;
        lock.writeLock().lock();
        try {
            while (segments.size() > 1) {
                Segment oldest = segments.peekFirst();
                if (oldest == null || oldest == activeSegment) {
                    break;
                }
                if (oldest.maxTimestamp() > cutoffTimestamp) {
                    break;
                }
                segments.removeFirst();
                minReadableOffset = oldest.lastOffset() + 1;
                bytesEvicted += oldest.sizeBytes();
            }
        } finally {
            lock.writeLock().unlock();
        }
        if (bytesEvicted > 0) {
            memoryManager.release(bytesEvicted);
        }
        return bytesEvicted;
    }

    public long evictOldestImmutableSegment(MemoryManager memoryManager) {
        long bytesEvicted = 0;
        lock.writeLock().lock();
        try {
            if (segments.size() <= 1) {
                return 0;
            }
            Segment oldest = segments.peekFirst();
            if (oldest == null || oldest == activeSegment) {
                return 0;
            }
            segments.removeFirst();
            minReadableOffset = oldest.lastOffset() + 1;
            bytesEvicted = oldest.sizeBytes();
        } finally {
            lock.writeLock().unlock();
        }
        if (bytesEvicted > 0) {
            memoryManager.release(bytesEvicted);
        }
        return bytesEvicted;
    }

    public OptionalLong oldestImmutableSegmentCreatedAt() {
        lock.readLock().lock();
        try {
            Segment oldest = segments.peekFirst();
            if (oldest == null || oldest == activeSegment) {
                return OptionalLong.empty();
            }
            return OptionalLong.of(oldest.createdAt());
        } finally {
            lock.readLock().unlock();
        }
    }

    public TopicPartition topicPartition() {
        return new TopicPartition(topic, partitionId);
    }

    public String topic() {
        return topic;
    }

    public int partitionId() {
        return partitionId;
    }

    private int estimateBytes(String key, byte[] payload, Map<String, String> headers) {
        int bytes = payload.length + 32;
        if (key != null) {
            bytes += key.getBytes(StandardCharsets.UTF_8).length;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            bytes += entry.getKey().getBytes(StandardCharsets.UTF_8).length;
            if (entry.getValue() != null) {
                bytes += entry.getValue().getBytes(StandardCharsets.UTF_8).length;
            }
        }
        return bytes;
    }
}
