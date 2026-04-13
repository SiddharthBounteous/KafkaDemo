package com.example.streambroker.service;

import com.example.streambroker.api.dto.CommitRequest;
import com.example.streambroker.api.dto.CommitResponse;
import com.example.streambroker.core.PartitionRuntime;
import com.example.streambroker.core.TopicState;
import com.example.streambroker.offset.OffsetStore;
import org.springframework.stereotype.Service;

@Service
public class CommitService {
    private final ConsumerGroupService consumerGroupService;
    private final TopicRegistry topicRegistry;
    private final OffsetStore offsetStore;

    public CommitService(ConsumerGroupService consumerGroupService, TopicRegistry topicRegistry, OffsetStore offsetStore) {
        this.consumerGroupService = consumerGroupService;
        this.topicRegistry = topicRegistry;
        this.offsetStore = offsetStore;
    }

    public CommitResponse commit(CommitRequest request) {
        consumerGroupService.assertOwnership(request.groupId(), request.consumerId(), request.topic(), request.partition());
        TopicState topicState = topicRegistry.getTopic(request.topic());
        PartitionRuntime partition = topicState.getPartition(request.partition());
        long endOffset = partition.endOffset();

        if (request.offset() >= endOffset) {
            throw new IllegalArgumentException("Committed offset must be less than endOffset " + endOffset);
        }

        long existing = offsetStore.getCommittedOffset(request.groupId(), request.topic(), request.partition()).orElse(-1L);
        if (request.offset() < existing) {
            throw new IllegalArgumentException("Commit regression: existing=" + existing + ", new=" + request.offset());
        }

        offsetStore.commit(
                request.groupId(),
                request.topic(),
                request.partition(),
                request.offset(),
                request.metadata()
        );

        return new CommitResponse(request.groupId(), request.topic(), request.partition(), request.offset(), "COMMITTED");
    }
}
