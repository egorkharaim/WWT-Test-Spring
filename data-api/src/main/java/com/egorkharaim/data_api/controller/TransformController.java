package com.egorkharaim.data_api.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.egorkharaim.data_api.dto.TransformRequest;
import com.egorkharaim.data_api.dto.TransformResponse;
import com.egorkharaim.data_api.service.TransformService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transform")
public class TransformController {

    private final TransformService transformService;
    private final String internalToken;

    public TransformController(TransformService transformService,
            @Value("${internal.token}") String internalToken) {
        this.transformService = transformService;
        this.internalToken = internalToken;
    }

    @PostMapping
    public TransformResponse transform(
            @Valid @RequestBody TransformRequest request,
            @RequestHeader(value = "X-Internal-Token", required = false) String providedToken) {
        if (providedToken == null || !internalToken.equals(providedToken)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String transformedText = transformService.transform(request.text());
        return new TransformResponse(transformedText);
    }

}
