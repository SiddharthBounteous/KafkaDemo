package com.example.streambroker.api;

import com.example.streambroker.api.dto.HeartbeatRequest;
import com.example.streambroker.api.dto.JoinGroupRequest;
import com.example.streambroker.api.dto.JoinGroupResponse;
import com.example.streambroker.api.dto.LagResponse;
import com.example.streambroker.service.ConsumerGroupService;
import com.example.streambroker.service.TopicRegistry;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/groups")
public class ConsumerGroupController {
    private final ConsumerGroupService consumerGroupService;
    private final TopicRegistry topicRegistry;

    public ConsumerGroupController(ConsumerGroupService consumerGroupService, TopicRegistry topicRegistry) {
        this.consumerGroupService = consumerGroupService;
        this.topicRegistry = topicRegistry;
    }

    @PostMapping("/join")
    public JoinGroupResponse join(@Valid @RequestBody JoinGroupRequest request) {
        return consumerGroupService.join(request, topicRegistry);
    }

    @PostMapping("/heartbeat")
    public ResponseEntity<Void> heartbeat(@Valid @RequestBody HeartbeatRequest request) {
        consumerGroupService.heartbeat(request.groupId(), request.consumerId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{groupId}/lag")
    public LagResponse lag(@PathVariable String groupId) {
        return consumerGroupService.groupLag(groupId, topicRegistry);
    }
}
