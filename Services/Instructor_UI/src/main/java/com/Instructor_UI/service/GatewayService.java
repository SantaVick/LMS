package com.Instructor_UI.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class GatewayService {

    private final WebClient webClient;

    @Value("${gateway.url}")
    private String gatewayUrl;

    public GatewayService(WebClient webClient) {
        this.webClient = webClient;
    }

    @SuppressWarnings("unchecked")
    public Mono<Map<String, Object>> getServiceHealth(String accessToken) {
        return webClient.get()
                .uri(gatewayUrl + "/actuator/health")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .onErrorResume(e -> Mono.just(Map.of("status", "DOWN", "error", e.getMessage())));
    }
}