package com.example.streambroker.api.dto;

import java.util.List;

public record FetchResponse(
        String topic,
        int partition,
        List<FetchRecordDto> records,
        long nextFetchOffset,
        long minReadableOffset,
        long endOffset
) {}
