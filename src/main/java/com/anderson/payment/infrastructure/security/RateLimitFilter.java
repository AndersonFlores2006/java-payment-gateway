package com.anderson.payment.infrastructure.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    @Value("${app.rate-limit.capacity:100}")
    private int capacity;

    @Value("${app.rate-limit.refill.tokens:10}")
    private int refillTokens;

    @Value("${app.rate-limit.refill.duration-minutes:1}")
    private long refillDurationMinutes;

    private final Map<String, RateLimitEntry> entries = new ConcurrentHashMap<>();

    private static class RateLimitEntry {
        final AtomicInteger tokens;
        volatile long lastRefill;

        RateLimitEntry(int tokens, long lastRefill) {
            this.tokens = new AtomicInteger(tokens);
            this.lastRefill = lastRefill;
        }
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String clientId = resolveClientId(request);
        long now = System.currentTimeMillis();
        long refillDurationMs = refillDurationMinutes * 60_000L;

        RateLimitEntry entry = entries.computeIfAbsent(clientId,
                k -> new RateLimitEntry(capacity, now));

        synchronized (entry) {
            long elapsed = now - entry.lastRefill;
            if (elapsed >= refillDurationMs) {
                entry.tokens.set(capacity);
                entry.lastRefill = now;
            }
        }

        int remaining = entry.tokens.decrementAndGet();
        if (remaining >= 0) {
            filterChain.doFilter(request, response);
        } else {
            entry.tokens.incrementAndGet(); // restore since we didn't allow
            log.warn("Rate limit exceeded for client {}", clientId);
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Rate limit exceeded\"}");
        }
    }

    private String resolveClientId(HttpServletRequest request) {
        String apiKey = request.getHeader("X-API-Key");
        if (apiKey != null && !apiKey.isBlank()) return apiKey;
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) return auth.substring(7);
        String ip = request.getRemoteAddr();
        return ip != null ? ip : "anonymous";
    }
}
