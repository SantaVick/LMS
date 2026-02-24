package com.Instructor_UI.service;

import com.Instructor_UI.dto.UserDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Service
public class UserService {

    private final WebClient webClient;

    @Value("${gateway.url}")
    private String gatewayUrl;

    public UserService(WebClient webClient) {
        this.webClient = webClient;
    }

    public List<UserDto> getAllUsers(String accessToken) {
        try {
            return webClient.get()
                    .uri(gatewayUrl + "/api/users")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<UserDto>>() {})
                    .block();
        } catch (WebClientResponseException.Unauthorized e) {
            throw new RuntimeException("Unauthorized access to user service", e);
        } catch (WebClientResponseException.Forbidden e) {
            throw new RuntimeException("Insufficient permissions to access user service", e);
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Failed to fetch users: " + e.getStatusCode(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error communicating with user service", e);
        }
    }

    public UserDto getUserById(String userId, String accessToken) {
        try {
            return webClient.get()
                    .uri(gatewayUrl + "/api/users/" + userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(UserDto.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            throw new RuntimeException("User not found with id: " + userId, e);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching user", e);
        }
    }
}