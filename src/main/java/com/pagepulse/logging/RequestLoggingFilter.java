package com.pagepulse.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final String REQUEST_ID = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        MDC.put(REQUEST_ID, requestId);

        long startTime = System.currentTimeMillis();
        
        try {
            // Log incoming
            if (request.getRequestURI().startsWith("/api")) {
                log.info("Incoming request: {} {}", request.getMethod(), request.getRequestURI());
            }

            filterChain.doFilter(request, response);
            
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            
            if (request.getRequestURI().startsWith("/api")) {
                log.info("{\"timestamp\":\"{}\", \"requestId\":\"{}\", \"url\":\"{}\", \"status\":{}, \"responseTime\":{}}",
                        java.time.Instant.now().toString(),
                        requestId,
                        request.getRequestURI(),
                        response.getStatus(),
                        duration);
            }
            
            MDC.remove(REQUEST_ID);
        }
    }
}
