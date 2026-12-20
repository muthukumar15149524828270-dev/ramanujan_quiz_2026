package com.college.ramanujanquiz.security;

import com.college.ramanujanquiz.config.AppProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {
    private static final long WINDOW_MS = 60_000L;

    private final AppProperties properties;
    private final ConcurrentHashMap<String, WindowCounter> generalBuckets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, WindowCounter> adminLoginBuckets = new ConcurrentHashMap<>();

    public RateLimitingFilter(AppProperties properties) {
        this.properties = properties;
    }

    private static class WindowCounter {
        final long windowStartMs;
        final AtomicInteger count = new AtomicInteger(0);

        WindowCounter(long windowStartMs) {
            this.windowStartMs = windowStartMs;
        }
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!properties.getRateLimit().isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();
        if (path.startsWith("/actuator/health")) {
            filterChain.doFilter(request, response);
            return;
        }

        String ip = extractClientIp(request);
        long now = System.currentTimeMillis();

        if ("/api/admin/auth/login".equals(path) && "POST".equalsIgnoreCase(request.getMethod())) {
            int limit = properties.getRateLimit().getAdminLoginPerMinutePerIp();
            if (!allow(adminLoginBuckets, ip, limit, now)) {
                writeTooManyRequests(response, "Too many login attempts. Please wait a minute and try again.");
                return;
            }
        } else if (path.startsWith("/api/")) {
            int limit = properties.getRateLimit().getRequestsPerMinutePerIp();
            if (!allow(generalBuckets, ip, limit, now)) {
                writeTooManyRequests(response, "Rate limit exceeded. Please slow down and try again.");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean allow(ConcurrentHashMap<String, WindowCounter> buckets, String key, int limit, long now) {
        WindowCounter counter = buckets.compute(key, (k, existing) -> {
            if (existing == null || now - existing.windowStartMs >= WINDOW_MS) {
                return new WindowCounter(now);
            }
            return existing;
        });
        return counter.count.incrementAndGet() <= limit;
    }

    private void writeTooManyRequests(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"status\":429,\"code\":\"RATE_LIMITED\",\"message\":\"" + message + "\"}");
    }

    private String extractClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Scheduled(fixedRate = 300_000L)
    public void cleanupExpiredWindows() {
        long cutoff = System.currentTimeMillis() - WINDOW_MS * 2;
        generalBuckets.entrySet().removeIf((Map.Entry<String, WindowCounter> e) -> e.getValue().windowStartMs < cutoff);
        adminLoginBuckets.entrySet().removeIf((Map.Entry<String, WindowCounter> e) -> e.getValue().windowStartMs < cutoff);
    }
}
