package com.example.streambroker.core;

import java.util.Map;

public record EventRecord(
        long offset,
        long timestamp,
        String key,
        Map<String, String> headers,
        byte[] payload,
        int approxSizeBytes
) {}
