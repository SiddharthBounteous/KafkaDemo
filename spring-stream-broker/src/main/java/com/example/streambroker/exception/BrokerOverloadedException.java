package com.example.streambroker.exception;

public class BrokerOverloadedException extends RuntimeException {
    private final long retryAfterMs;

    public BrokerOverloadedException(String message, long retryAfterMs) {
        super(message);
        this.retryAfterMs = retryAfterMs;
    }

    public long getRetryAfterMs() {
        return retryAfterMs;
    }
}
