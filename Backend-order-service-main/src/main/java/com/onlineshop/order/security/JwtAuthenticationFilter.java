package com.onlineshop.order.security;


//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpFilter;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.core.annotation.Order;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import java.security.Key;
//
///**
// * JWT Authentication Filter that verifies JWT tokens in Authorization header.
// */
//@Component
//@Order(1)  // Ensure early filtering
//public class JwtAuthenticationFilter extends HttpFilter {
//
//    private final Key key = Keys.hmacShaKeyFor("mysecretkeymysecretkeymysecretkey12".getBytes(StandardCharsets.UTF_8));
//
//    @Override
//    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
//            throws IOException, ServletException {
//
//        String authHeader = request.getHeader("Authorization");
//
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            response.getWriter().write("Missing Authorization Bearer token");
//            return;
//        }
//
//        String token = authHeader.substring(7);
//
//        try {
//            Claims claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
//
//            String userIdStr = claims.getSubject();
//            if (userIdStr == null || userIdStr.isEmpty()) {
//                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                response.getWriter().write("Invalid JWT token: missing subject");
//                return;
//            }
//
//            Long userId = Long.parseLong(userIdStr);
//            request.setAttribute("userId", userId);
//
//        } catch (Exception e) {
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            response.getWriter().write("Invalid or expired JWT token");
//            return;
//        }
//
//        chain.doFilter(request, response);
//    }
//}

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JWT Authentication Filter for testing.
 * Skips actual JWT validation and injects a dummy userId into the request for development/testing.
 */
@Component
@Order(1)  // Ensure this filter runs early in the chain
public class JwtAuthenticationFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {

        // Inject a dummy userId into request attributes for testing only
        request.setAttribute("userId", 1L);

        // Continue filter chain
        chain.doFilter(request, response);
    }
}