package com.spring.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {

    private final RestTemplate restTemplate;

    public UserClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getUserEmail(Long userId) {
        // Use service name for Eureka discovery
        String url = "http://user-service/api/users/" + userId + "/email";
        try {
            // User Service returns plain String (email), not UserResponse object
            String email = restTemplate.getForObject(url, String.class);
            return email;
        } catch (Exception e) {
            System.err.println("Error calling User Service at " + url + ": " + e.getMessage());
            return null;
        }
    }
}
