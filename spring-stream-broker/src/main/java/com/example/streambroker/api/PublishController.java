package com.example.streambroker.api;

import com.example.streambroker.api.dto.AppendResponse;
import com.example.streambroker.api.dto.PublishBatchRequest;
import com.example.streambroker.api.dto.PublishBatchResponse;
import com.example.streambroker.api.dto.PublishRequest;
import com.example.streambroker.service.PublishService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/events")
public class PublishController {
    private final PublishService publishService;

    public PublishController(PublishService publishService) {
        this.publishService = publishService;
    }

    @PostMapping("/publish")
    public AppendResponse publish(@Valid @RequestBody PublishRequest request) {
        return publishService.publish(request);
    }

    @PostMapping("/publish-batch")
    public PublishBatchResponse publishBatch(@Valid @RequestBody PublishBatchRequest request) {
        return publishService.publishBatch(request);
    }
}
