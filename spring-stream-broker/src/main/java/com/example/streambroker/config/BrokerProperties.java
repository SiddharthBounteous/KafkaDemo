package com.example.streambroker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "broker")
public class BrokerProperties {
    private long memorySoftLimitBytes = 134_217_728L;
    private long memoryHardLimitBytes = 268_435_456L;
    private int defaultMaxFetchRecords = 500;
    private int defaultMaxFetchBytes = 1_048_576;
    private long retentionScanIntervalMs = 1_000L;

    public long getMemorySoftLimitBytes() {
        return memorySoftLimitBytes;
    }

    public void setMemorySoftLimitBytes(long memorySoftLimitBytes) {
        this.memorySoftLimitBytes = memorySoftLimitBytes;
    }

    public long getMemoryHardLimitBytes() {
        return memoryHardLimitBytes;
    }

    public void setMemoryHardLimitBytes(long memoryHardLimitBytes) {
        this.memoryHardLimitBytes = memoryHardLimitBytes;
    }

    public int getDefaultMaxFetchRecords() {
        return defaultMaxFetchRecords;
    }

    public void setDefaultMaxFetchRecords(int defaultMaxFetchRecords) {
        this.defaultMaxFetchRecords = defaultMaxFetchRecords;
    }

    public int getDefaultMaxFetchBytes() {
        return defaultMaxFetchBytes;
    }

    public void setDefaultMaxFetchBytes(int defaultMaxFetchBytes) {
        this.defaultMaxFetchBytes = defaultMaxFetchBytes;
    }

    public long getRetentionScanIntervalMs() {
        return retentionScanIntervalMs;
    }

    public void setRetentionScanIntervalMs(long retentionScanIntervalMs) {
        this.retentionScanIntervalMs = retentionScanIntervalMs;
    }
}
