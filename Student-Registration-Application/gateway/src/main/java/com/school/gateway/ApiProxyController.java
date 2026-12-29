package com.school.gateway;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
public class ApiProxyController {
    private static final Logger log = LoggerFactory.getLogger(ApiProxyController.class);
    private static final Set<String> HOP_BY_HOP_HEADERS = Set.of(
            "connection", "content-length", "host", "transfer-encoding", "upgrade");

    private final WebClient webClient;
    private final String admissionsUrl;
    private final String assessmentUrl;
    private final String placementUrl;
    private final String transportUrl;
    private final String academicUrl;
    private final String progressUrl;
    private final String authUserUrl;

    public ApiProxyController(
            WebClient.Builder webClientBuilder,
            @Value("${services.admissions-url}") String admissionsUrl,
            @Value("${services.assessment-url}") String assessmentUrl,
            @Value("${services.placement-url}") String placementUrl,
            @Value("${services.transport-url}") String transportUrl,
            @Value("${services.academic-url}") String academicUrl,
            @Value("${services.progress-url}") String progressUrl,
            @Value("${services.auth-user-url}") String authUserUrl) {
        this.webClient = webClientBuilder.build();
        this.admissionsUrl = admissionsUrl;
        this.assessmentUrl = assessmentUrl;
        this.placementUrl = placementUrl;
        this.transportUrl = transportUrl;
        this.academicUrl = academicUrl;
        this.progressUrl = progressUrl;
        this.authUserUrl = authUserUrl;
    }

    @RequestMapping("/api/v1/**")
    public Mono<ResponseEntity<byte[]>> forward(
            ServerWebExchange exchange,
            @RequestBody(required = false) Mono<byte[]> requestBody) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getRawPath();
        String serviceUrl = serviceUrlFor(path);
        if (serviceUrl == null) {
            return Mono.just(jsonResponse(HttpStatus.NOT_FOUND, "{\"message\":\"No service route for API path\"}"));
        }

        String target = serviceUrl + path;
        String query = request.getURI().getRawQuery();
        if (query != null && !query.isBlank()) {
            target += "?" + query;
        }

        HttpMethod method = request.getMethod();
        if (method == null) {
            return Mono.just(jsonResponse(HttpStatus.METHOD_NOT_ALLOWED, "{\"message\":\"HTTP method is required\"}"));
        }
        Mono<byte[]> body = requestBody == null ? Mono.just(new byte[0]) : requestBody.defaultIfEmpty(new byte[0]);
        URI targetUri = URI.create(target);

        return body.flatMap(bytes -> {
            WebClient.RequestBodySpec requestSpec = webClient.method(method)
                    .uri(targetUri)
                    .headers(headers -> copyRequestHeaders(request.getHeaders(), headers));
            WebClient.RequestHeadersSpec<?> outbound = bytes.length == 0
                    ? requestSpec
                    : requestSpec.body(BodyInserters.fromValue(bytes));
            return outbound.exchangeToMono(upstream -> {
                HttpStatus status = HttpStatus.valueOf(upstream.statusCode().value());
                HttpHeaders responseHeaders = new HttpHeaders();
                upstream.headers().asHttpHeaders().forEach((name, values) -> {
                    if (!isHopByHop(name)) {
                        responseHeaders.put(name, values);
                    }
                });
                return upstream.bodyToMono(byte[].class)
                        .defaultIfEmpty(new byte[0])
                        .map(responseBytes -> ResponseEntity.status(status)
                                .headers(responseHeaders)
                                .body(responseBytes));
            });
        }).onErrorResume(WebClientRequestException.class, exception -> {
            log.error("Upstream request failed for {}", path, exception);
            return Mono.just(jsonResponse(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "{\"message\":\"The requested service is unavailable\"}"));
        });
    }

    private String serviceUrlFor(String path) {
        if (path.startsWith("/api/v1/auth/")
                || path.startsWith("/api/v1/relationships/")) {
            return authUserUrl;
        }
        if (path.matches("^/api/v1/students/[^/]+/progress-card(?:/.*)?$")) {
            return progressUrl;
        }
        if (path.startsWith("/api/v1/admissions/")) {
            return admissionsUrl;
        }
        if (path.startsWith("/api/v1/exams/")) {
            return assessmentUrl;
        }
        if (path.startsWith("/api/v1/enrollments/")
                || path.startsWith("/api/v1/fees/")) {
            return placementUrl;
        }
        if (path.startsWith("/api/v1/transport/")) {
            return transportUrl;
        }
        if (path.startsWith("/api/v1/academic/")
                || path.startsWith("/api/v1/dashboard/")
                || path.startsWith("/api/v1/sections/")) {
            return academicUrl;
        }
        return null;
    }

    private static void copyRequestHeaders(HttpHeaders source, HttpHeaders target) {
        source.forEach((name, values) -> {
            if (!isHopByHop(name)) {
                target.put(name, values);
            }
        });
    }

    private static boolean isHopByHop(String name) {
        return HOP_BY_HOP_HEADERS.contains(name.toLowerCase());
    }

    private static ResponseEntity<byte[]> jsonResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(message.getBytes(StandardCharsets.UTF_8));
    }
}
