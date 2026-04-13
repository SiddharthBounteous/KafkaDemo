package com.example.streambroker.retention;

import com.example.streambroker.service.ConsumerGroupService;
import com.example.streambroker.service.TopicRegistry;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class GroupReaperJob {
    private final ConsumerGroupService consumerGroupService;
    private final TopicRegistry topicRegistry;

    public GroupReaperJob(ConsumerGroupService consumerGroupService, TopicRegistry topicRegistry) {
        this.consumerGroupService = consumerGroupService;
        this.topicRegistry = topicRegistry;
    }

    @Scheduled(fixedDelayString = "${broker.retention-scan-interval-ms:1000}")
    public void cleanupExpiredMembers() {
        consumerGroupService.cleanupExpiredMembers(topicRegistry);
    }
}
