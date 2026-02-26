package com.ecommerce.gateway.config;

import com.ecommerce.gateway.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // Routes are now configured in application.yml
    // This Java configuration is disabled to avoid conflicts
    
    /*
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // User Service Routes - Public endpoints MUST come first and be more specific
                .route("user-service-login", r -> r
                        .path("/api/users/login")
                        .uri("lb://user-service"))
                
                .route("user-service-register", r -> r
                        .path("/api/users/register")
                        .uri("lb://user-service"))
                
                .route("user-service-verify", r -> r
                        .path("/api/users/verify/**")
                        .uri("lb://user-service"))
                
                // User Service Routes (Protected) - More general pattern comes after
                .route("user-service-protected", r -> r
                        .path("/api/users/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri("lb://user-service"))

                // Product Service Routes (Public for browsing)
                .route("product-service-public", r -> r
                        .path("/api/products", "/api/products/**")
                        .uri("lb://product-service"))

                // Order Service Routes (Protected)
                .route("order-service", r -> r
                        .path("/api/orders/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri("lb://order-service"))

                // Cart Routes (Protected)
                .route("cart-service", r -> r
                        .path("/api/cart/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri("lb://order-service"))

                // Payment Service Routes (Protected)
                .route("payment-service", r -> r
                        .path("/api/payments/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri("lb://payment-service"))

                // Notification Service Routes (Protected)
                .route("notification-service", r -> r
                        .path("/api/notifications/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config())))
                        .uri("lb://notification-service"))

                .build();
    }
    */
}
