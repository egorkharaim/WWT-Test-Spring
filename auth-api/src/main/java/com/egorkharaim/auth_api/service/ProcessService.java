package com.egorkharaim.auth_api.service;

import com.egorkharaim.auth_api.dto.ProcessRequest;
import com.egorkharaim.auth_api.dto.ProcessResponse;
import com.egorkharaim.auth_api.entity.ProcessingLog;
import com.egorkharaim.auth_api.entity.User;
import com.egorkharaim.auth_api.repository.ProcessingLogRepository;
import com.egorkharaim.auth_api.repository.UserRepository;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Service
public class ProcessService {
    private final UserRepository userRepository;
    private final ProcessingLogRepository logRepository;
    private final RestClient dataApi;
    private final String internalToken;

    public ProcessService(UserRepository userRepository, ProcessingLogRepository logRepository,
            @Value("${data-api.url}") String dataApiUrl, @Value("${internal.token}") String internalToken) {
        this.userRepository = userRepository;
        this.logRepository = logRepository;
        this.internalToken = internalToken;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        this.dataApi = RestClient.builder().baseUrl(dataApiUrl).requestFactory(requestFactory).build();
    }

    public ProcessResponse process(UUID userId, ProcessRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        ProcessResponse response;
        try {
            response = dataApi.post().uri("/api/transform")
                    .header("X-Internal-Token", internalToken)
                    .body(request)
                    .retrieve()
                    .body(ProcessResponse.class);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Data service unavailable");
        }
        if (response == null || response.result() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid data service response");
        }
        logRepository.save(new ProcessingLog(user, request.text(), response.result()));
        return response;
    }
}
