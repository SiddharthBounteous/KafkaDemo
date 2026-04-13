package com.example.streambroker.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Segment {
    private final long baseOffset;
    private final int maxBytes;
    private final long createdAt;
    private final List<EventRecord> records = new ArrayList<>();

    private int sizeBytes = 0;
    private long maxTimestamp = 0;

    public Segment(long baseOffset, int maxBytes, long createdAt) {
        this.baseOffset = baseOffset;
        this.maxBytes = maxBytes;
        this.createdAt = createdAt;
    }

    public boolean canFit(int bytes) {
        return sizeBytes + bytes <= maxBytes;
    }

    public void append(EventRecord record) {
        records.add(record);
        sizeBytes += record.approxSizeBytes();
        maxTimestamp = Math.max(maxTimestamp, record.timestamp());
    }

    public boolean isEmpty() {
        return records.isEmpty();
    }

    public List<EventRecord> recordsFrom(long offset) {
        List<EventRecord> out = new ArrayList<>();
        for (EventRecord record : records) {
            if (record.offset() >= offset) {
                out.add(record);
            }
        }
        return out;
    }

    public List<EventRecord> records() {
        return Collections.unmodifiableList(records);
    }

    public long lastOffset() {
        if (records.isEmpty()) {
            return baseOffset - 1;
        }
        return records.get(records.size() - 1).offset();
    }

    public long createdAt() {
        return createdAt;
    }

    public long maxTimestamp() {
        return maxTimestamp;
    }

    public int sizeBytes() {
        return sizeBytes;
    }

    public int maxBytes() {
        return maxBytes;
    }

    public long baseOffset() {
        return baseOffset;
    }
}
