package com.cleanarchitecture.webapi.infrastructure;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Global per-client rate limiting with a stricter policy for authentication
 * endpoints. Limits are configurable (see application.yml).
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
class RateLimitingFilter extends OncePerRequestFilter {

    private static final Set<String> AUTH_PATHS = Set.of(
        "/users/register", "/users/login", "/users/refresh-token");

    private final long globalPermitLimit;
    private final Duration globalWindow;
    private final long authPermitLimit;
    private final Duration authWindow;
    private final Map<String, Bucket> globalBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> authBuckets = new ConcurrentHashMap<>();

    RateLimitingFilter(
            @Value("${rate-limiting.global.permit-limit:100}") long globalPermitLimit,
            @Value("${rate-limiting.global.window-in-seconds:60}") long globalWindowSeconds,
            @Value("${rate-limiting.authentication.permit-limit:10}") long authPermitLimit,
            @Value("${rate-limiting.authentication.window-in-seconds:60}") long authWindowSeconds) {
        this.globalPermitLimit = globalPermitLimit;
        this.globalWindow = Duration.ofSeconds(globalWindowSeconds);
        this.authPermitLimit = authPermitLimit;
        this.authWindow = Duration.ofSeconds(authWindowSeconds);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String clientKey = getPartitionKey(request);
        Bucket globalBucket = globalBuckets.computeIfAbsent(
            clientKey, key -> newBucket(globalPermitLimit, globalWindow));

        if (!globalBucket.tryConsume(1)) {
            reject(response);
            return;
        }

        if (AUTH_PATHS.contains(request.getRequestURI())) {
            Bucket authBucket = authBuckets.computeIfAbsent(
                clientKey, key -> newBucket(authPermitLimit, authWindow));
            if (!authBucket.tryConsume(1)) {
                reject(response);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private static String getPartitionKey(HttpServletRequest request) {
        var authentication = org.springframework.security.core.context.SecurityContextHolder
            .getContext()
            .getAuthentication();

        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() != null
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return authentication.getName();
        }

        return request.getRemoteAddr() == null ? "anonymous" : request.getRemoteAddr();
    }

    private static void reject(HttpServletResponse response) {
        response.setStatus(429);
    }

    private static Bucket newBucket(long permitLimit, Duration window) {
        return Bucket.builder()
            .addLimit(Bandwidth.builder()
                .capacity(permitLimit)
                .refillIntervally(permitLimit, window)
                .build())
            .build();
    }
}
