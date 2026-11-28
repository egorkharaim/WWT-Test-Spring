package com.egorkharaim.auth_api.controller;

import com.egorkharaim.auth_api.dto.ProcessRequest;
import com.egorkharaim.auth_api.dto.ProcessResponse;
import com.egorkharaim.auth_api.service.ProcessService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/process")
public class ProcessController {
    private final ProcessService processService;

    public ProcessController(ProcessService processService) {
        this.processService = processService;
    }

    @PostMapping
    public ProcessResponse process(@AuthenticationPrincipal UUID userId, @Valid @RequestBody ProcessRequest request) {
        return processService.process(userId, request);
    }
}
