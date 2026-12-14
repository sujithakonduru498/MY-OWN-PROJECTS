package com.school.gateway;

import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GatewayRequestLoggingFilter implements WebFilter {
    private static final Logger log = LoggerFactory.getLogger(GatewayRequestLoggingFilter.class);
    private static final String CORRELATION_HEADER = "X-Correlation-ID";
    private static final Pattern SAFE_CORRELATION_ID = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = safeCorrelationId(
                exchange.getRequest().getHeaders().getFirst(CORRELATION_HEADER));
        ServerHttpRequest request = exchange.getRequest()
                .mutate()
                .headers(headers -> headers.set(CORRELATION_HEADER, correlationId))
                .build();
        ServerWebExchange correlatedExchange = exchange.mutate()
                .request(request)
                .build();
        exchange.getResponse().getHeaders().set(CORRELATION_HEADER, correlationId);

        long startNanos = System.nanoTime();
        return chain.filter(correlatedExchange)
                .doOnSuccess(ignored -> logRequest(correlatedExchange, correlationId, startNanos, null))
                .doOnError(exception -> logRequest(correlatedExchange, correlationId, startNanos, exception));
    }

    private void logRequest(
            ServerWebExchange exchange,
            String correlationId,
            long startNanos,
            Throwable exception) {
        HttpStatusCode responseStatus = exchange.getResponse().getStatusCode();
        int status = responseStatus == null ? 200 : responseStatus.value();
        long durationMillis = (System.nanoTime() - startNanos) / 1_000_000;
        String method = exchange.getRequest().getMethod() == null
                ? "UNKNOWN"
                : exchange.getRequest().getMethod().name();
        String path = exchange.getRequest().getURI().getRawPath();

        if (exception != null || status >= 500) {
            log.error(
                    "HTTP request completed service=api-gateway method={} path={} status={} durationMs={} correlationId={}",
                    method, path, status, durationMillis, correlationId, exception);
        } else if (status >= 400) {
            log.warn(
                    "HTTP request completed service=api-gateway method={} path={} status={} durationMs={} correlationId={}",
                    method, path, status, durationMillis, correlationId);
        } else {
            log.info(
                    "HTTP request completed service=api-gateway method={} path={} status={} durationMs={} correlationId={}",
                    method, path, status, durationMillis, correlationId);
        }
    }

    private static String safeCorrelationId(String suppliedId) {
        if (suppliedId != null && SAFE_CORRELATION_ID.matcher(suppliedId).matches()) {
            return suppliedId;
        }
        return UUID.randomUUID().toString();
    }
}
