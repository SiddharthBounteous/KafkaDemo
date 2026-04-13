package com.example.streambroker.api;

import com.example.streambroker.api.dto.CreateTopicRequest;
import com.example.streambroker.api.dto.TopicDescriptionResponse;
import com.example.streambroker.core.TopicConfig;
import com.example.streambroker.core.TopicState;
import com.example.streambroker.service.TopicRegistry;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/topics")
public class TopicController {
    private final TopicRegistry topicRegistry;

    public TopicController(TopicRegistry topicRegistry) {
        this.topicRegistry = topicRegistry;
    }

    @PostMapping
    public ResponseEntity<TopicDescriptionResponse> create(@Valid @RequestBody CreateTopicRequest request) {
        TopicConfig config = new TopicConfig(
                request.name(),
                request.partitionCount(),
                request.retentionMs(),
                request.retentionBytes(),
                request.segmentBytes(),
                "DELETE"
        );
        TopicState state = topicRegistry.createTopic(config);
        return ResponseEntity.ok(toResponse(state));
    }

    @GetMapping
    public List<TopicDescriptionResponse> list() {
        return topicRegistry.allTopics().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{topic}")
    public TopicDescriptionResponse get(@PathVariable String topic) {
        return toResponse(topicRegistry.getTopic(topic));
    }

    @DeleteMapping("/{topic}")
    public ResponseEntity<Void> delete(@PathVariable String topic) {
        topicRegistry.deleteTopic(topic);
        return ResponseEntity.noContent().build();
    }

    private TopicDescriptionResponse toResponse(TopicState state) {
        return new TopicDescriptionResponse(
                state.config().name(),
                state.config().partitionCount(),
                state.config().retentionMs(),
                state.config().retentionBytes(),
                state.config().segmentBytes(),
                state.totalBytesInMemory()
        );
    }
}
