package com.example.streambroker.service;

import com.example.streambroker.config.BrokerProperties;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class MemoryManager {
    private final BrokerProperties brokerProperties;
    private final AtomicLong currentBytes = new AtomicLong(0);

    public MemoryManager(BrokerProperties brokerProperties) {
        this.brokerProperties = brokerProperties;
    }

    public boolean reserve(long bytes) {
        while (true) {
            long current = currentBytes.get();
            long next = current + bytes;
            if (next > brokerProperties.getMemoryHardLimitBytes()) {
                return false;
            }
            if (currentBytes.compareAndSet(current, next)) {
                return true;
            }
        }
    }

    public void release(long bytes) {
        while (true) {
            long current = currentBytes.get();
            long next = Math.max(0, current - bytes);
            if (currentBytes.compareAndSet(current, next)) {
                return;
            }
        }
    }

    public long currentBytes() {
        return currentBytes.get();
    }

    public boolean isSoftLimitExceeded() {
        return currentBytes.get() > brokerProperties.getMemorySoftLimitBytes();
    }
}
