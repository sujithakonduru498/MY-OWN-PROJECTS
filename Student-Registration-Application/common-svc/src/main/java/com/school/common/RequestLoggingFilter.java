package com.school.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final String CORRELATION_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_MDC_KEY = "correlationId";
    private static final Pattern SAFE_CORRELATION_ID = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    private final String serviceName;

    public RequestLoggingFilter(@Value("${spring.application.name:school-service}") String serviceName) {
        this.serviceName = serviceName;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String correlationId = safeCorrelationId(request.getHeader(CORRELATION_HEADER));
        response.setHeader(CORRELATION_HEADER, correlationId);

        String previousCorrelationId = MDC.get(CORRELATION_MDC_KEY);
        String previousServiceName = MDC.get("service");
        MDC.put(CORRELATION_MDC_KEY, correlationId);
        MDC.put("service", serviceName);

        long startNanos = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } catch (IOException | ServletException | RuntimeException exception) {
            log.error(
                    "Request processing threw an exception service={} method={} path={} correlationId={}",
                    serviceName,
                    request.getMethod(),
                    request.getRequestURI(),
                    correlationId,
                    exception);
            throw exception;
        } finally {
            long durationMillis = (System.nanoTime() - startNanos) / 1_000_000;
            logRequest(
                    response.getStatus(),
                    request.getMethod(),
                    request.getRequestURI(),
                    durationMillis,
                    correlationId);
            restoreMdc(CORRELATION_MDC_KEY, previousCorrelationId);
            restoreMdc("service", previousServiceName);
        }
    }

    private void logRequest(
            int status,
            String method,
            String path,
            long durationMillis,
            String correlationId) {
        if (status >= 500) {
            log.error(
                    "HTTP request completed service={} method={} path={} status={} durationMs={} correlationId={}",
                    serviceName, method, path, status, durationMillis, correlationId);
        } else if (status >= 400) {
            log.warn(
                    "HTTP request completed service={} method={} path={} status={} durationMs={} correlationId={}",
                    serviceName, method, path, status, durationMillis, correlationId);
        } else {
            log.info(
                    "HTTP request completed service={} method={} path={} status={} durationMs={} correlationId={}",
                    serviceName, method, path, status, durationMillis, correlationId);
        }
    }

    private static String safeCorrelationId(String suppliedId) {
        if (suppliedId != null && SAFE_CORRELATION_ID.matcher(suppliedId).matches()) {
            return suppliedId;
        }
        return UUID.randomUUID().toString();
    }

    private static void restoreMdc(String key, String previousValue) {
        if (previousValue == null) {
            MDC.remove(key);
        } else {
            MDC.put(key, previousValue);
        }
    }
}
