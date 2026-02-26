package com.example.payment_service.service;
 
import com.example.payment_service.model.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
 
@Service
@RequiredArgsConstructor
public class UserRestClient {
 
    private final RestTemplate restTemplate;
 
    @Value("${user.service.url:http://localhost:8000}")
    private String userServiceUrl;
 
    public String fetchUserEmail(Long userId) {
        String url = userServiceUrl + "/api/users/" + userId + "/email";
     
        String raw = restTemplate.getForObject(url, String.class);
        System.out.println("USER-SERVICE RAW RESPONSE = " + raw);
     
        // If your user-service returns plain email string:
        if (raw != null && raw.contains("@")) return raw.replace("\"","");
     
        return null;
    }
     
}
 