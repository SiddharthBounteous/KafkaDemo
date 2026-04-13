package com.example.streambroker.api;

import com.example.streambroker.api.dto.CommitRequest;
import com.example.streambroker.api.dto.CommitResponse;
import com.example.streambroker.api.dto.FetchRequest;
import com.example.streambroker.api.dto.FetchResponse;
import com.example.streambroker.service.CommitService;
import com.example.streambroker.service.FetchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/consume")
public class ConsumeController {
    private final FetchService fetchService;
    private final CommitService commitService;

    public ConsumeController(FetchService fetchService, CommitService commitService) {
        this.fetchService = fetchService;
        this.commitService = commitService;
    }

    @PostMapping("/fetch")
    public FetchResponse fetch(@Valid @RequestBody FetchRequest request) {
        return fetchService.fetch(request);
    }

    @PostMapping("/commit")
    public CommitResponse commit(@Valid @RequestBody CommitRequest request) {
        return commitService.commit(request);
    }
}
