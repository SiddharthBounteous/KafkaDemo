package com.example.streambroker.service;

import com.example.streambroker.api.dto.FetchRecordDto;
import com.example.streambroker.api.dto.FetchRequest;
import com.example.streambroker.api.dto.FetchResponse;
import com.example.streambroker.api.dto.StartOffsetType;
import com.example.streambroker.config.BrokerProperties;
import com.example.streambroker.core.EventRecord;
import com.example.streambroker.core.PartitionRuntime;
import com.example.streambroker.core.TopicState;
import com.example.streambroker.metrics.BrokerMetrics;
import com.example.streambroker.offset.OffsetStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FetchService {
    private final TopicRegistry topicRegistry;
    private final ConsumerGroupService consumerGroupService;
    private final OffsetStore offsetStore;
    private final BrokerProperties brokerProperties;
    private final BrokerMetrics brokerMetrics;

    public FetchService(TopicRegistry topicRegistry,
                        ConsumerGroupService consumerGroupService,
                        OffsetStore offsetStore,
                        BrokerProperties brokerProperties,
                        BrokerMetrics brokerMetrics) {
        this.topicRegistry = topicRegistry;
        this.consumerGroupService = consumerGroupService;
        this.offsetStore = offsetStore;
        this.brokerProperties = brokerProperties;
        this.brokerMetrics = brokerMetrics;
    }

    public FetchResponse fetch(FetchRequest request) {
        consumerGroupService.assertOwnership(request.groupId(), request.consumerId(), request.topic(), request.partition());

        TopicState topicState = topicRegistry.getTopic(request.topic());
        PartitionRuntime partition = topicState.getPartition(request.partition());

        long startOffset = resolveStartOffset(request, partition);
        int maxRecords = request.maxRecords() != null ? request.maxRecords() : brokerProperties.getDefaultMaxFetchRecords();
        int maxBytes = request.maxBytes() != null ? request.maxBytes() : brokerProperties.getDefaultMaxFetchBytes();

        List<EventRecord> records = partition.read(startOffset, maxRecords, maxBytes);
        List<FetchRecordDto> mapped = records.stream()
                .map(r -> new FetchRecordDto(r.offset(), r.timestamp(), r.key(), r.headers(), r.payload()))
                .toList();

        long nextFetchOffset = records.isEmpty()
                ? startOffset
                : records.get(records.size() - 1).offset() + 1;

        if (!records.isEmpty() && consumerGroupService.isAutoCommit(request.groupId(), request.consumerId())) {
            offsetStore.commit(
                    request.groupId(),
                    request.topic(),
                    request.partition(),
                    records.get(records.size() - 1).offset(),
                    "auto-commit-on-fetch"
            );
        }

        brokerMetrics.recordFetch(records.size());
        return new FetchResponse(
                request.topic(),
                request.partition(),
                mapped,
                nextFetchOffset,
                partition.minReadableOffset(),
                partition.endOffset()
        );
    }

    private long resolveStartOffset(FetchRequest request, PartitionRuntime partition) {
        return switch (request.startType()) {
            case EARLIEST -> partition.minReadableOffset();
            case LATEST -> partition.endOffset();
            case COMMITTED -> offsetStore.getCommittedOffset(
                    request.groupId(), request.topic(), request.partition()
            ).orElse(partition.minReadableOffset() - 1) + 1;
            case ABSOLUTE -> {
                if (request.absoluteOffset() == null) {
                    throw new IllegalArgumentException("absoluteOffset is required when startType=ABSOLUTE");
                }
                yield request.absoluteOffset();
            }
        };
    }
}
