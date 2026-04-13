package com.example.streambroker.exception;

public class OffsetOutOfRangeException extends RuntimeException {
    private final long minReadableOffset;
    private final long endOffset;

    public OffsetOutOfRangeException(String message, long minReadableOffset, long endOffset) {
        super(message);
        this.minReadableOffset = minReadableOffset;
        this.endOffset = endOffset;
    }

    public long getMinReadableOffset() {
        return minReadableOffset;
    }

    public long getEndOffset() {
        return endOffset;
    }
}
