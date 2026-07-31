package com.cleanarchitecture.webapi.infrastructure;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
class RequestContextLoggingFilter extends OncePerRequestFilter {

    static final String CORRELATION_ID_HEADER = "Correlation-Id";
    private static final Logger log = LoggerFactory.getLogger(RequestContextLoggingFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String correlationId = getCorrelationId(request);

        long startedAt = System.nanoTime();

        MDC.put("CorrelationId", correlationId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000;
            log.info("HTTP {} {} responded {} in {} ms",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                elapsedMillis);
            MDC.remove("CorrelationId");
        }
    }

    private static String getCorrelationId(HttpServletRequest request) {
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        return correlationId != null ? correlationId : request.getRequestId();
    }
}
