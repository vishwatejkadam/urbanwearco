package com.ecommerce.gateway.filter;

import com.ecommerce.gateway.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    public JwtAuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getPath().toString();
            
            System.out.println("=== JWT Filter Debug ===");
            System.out.println("Path: " + path);
            System.out.println("Is Public: " + isPublicEndpoint(path));

            // Skip authentication for public endpoints
            if (isPublicEndpoint(path)) {
                System.out.println("Allowing public endpoint: " + path);
                return chain.filter(exchange);
            }

            // Check if Authorization header exists
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                System.out.println("Missing authorization header for: " + path);
                return onError(exchange, "Missing authorization header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange, "Invalid authorization header", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);

            try {
                if (!jwtUtil.validateToken(token)) {
                    return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
                }

                // Extract userId and username from token
                String userId = jwtUtil.getUserIdFromToken(token);
                String username = jwtUtil.getUsernameFromToken(token);
                
                System.out.println("Extracted userId: " + userId);
                System.out.println("Extracted username: " + username);
                
                // Validate userId is not null or empty
                if (userId == null || userId.isEmpty()) {
                    System.err.println("ERROR: userId is null or empty in token for path: " + path);
                    return onError(exchange, "Invalid token: missing userId", HttpStatus.UNAUTHORIZED);
                }
                
                // Add both to request headers for downstream services
                ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate();
                
                requestBuilder.header("X-User-Id", userId);
                if (username != null) {
                    requestBuilder.header("X-Username", username);
                }
                
                ServerHttpRequest modifiedRequest = requestBuilder.build();
                return chain.filter(exchange.mutate().request(modifiedRequest).build());

            } catch (Exception e) {
                System.out.println("JWT validation error: " + e.getMessage());
                e.printStackTrace();
                return onError(exchange, "JWT validation failed: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private boolean isPublicEndpoint(String path) {
        // Public endpoints that don't require authentication
        return path.startsWith("/api/users/register") ||
               path.startsWith("/api/users/login") ||
               path.startsWith("/api/users/verify") ||
               path.startsWith("/api/products") ||
               path.contains("/actuator") ||
               path.contains("/eureka");
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        response.getHeaders().add("Content-Type", "application/json");
        String errorMessage = "{\"error\":\"" + err + "\"}";
        return response.writeWith(Mono.just(response.bufferFactory().wrap(errorMessage.getBytes())));
    }

    public static class Config {
        // Configuration properties if needed
    }
}
