package com.cse.bugtracker.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Basic per-session rate limiter - addresses the "no rate limiting"
 * problem discussed. Without this, a single misbehaving client (or a
 * scripted attack) could hammer the API thousands of times per second.
 * This caps each session to 100 requests per minute; beyond that the
 * caller gets a 429 instead of the request reaching the database.
 *
 * NOTE: bucket state here is in-memory, fine for a single instance.
 * If this app is later scaled to multiple instances, move bucket state
 * to a shared store (e.g. Redis) so the limit applies across instances.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        if (!request.getRequestURI().startsWith("/bug_tracker/api/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = request.getSession(true).getId();
        Bucket bucket = buckets.computeIfAbsent(key, k -> Bucket.builder()
                .addLimit(Bandwidth.classic(100, io.github.bucket4j.Refill.greedy(100, Duration.ofMinutes(1))))
                .build());

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"success\":false,\"errorCode\":\"RATE_LIMIT_EXCEEDED\",\"message\":\"Too many requests. Please slow down.\"}");
        }
    }
}
