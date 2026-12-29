package com.school.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class JwtGatewayFilter implements WebFilter {
    private final SecretKey key;

    public JwtGatewayFilter(@Value("${app.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        boolean corsPreflight = exchange.getRequest().getMethod() == HttpMethod.OPTIONS
                && exchange.getRequest().getHeaders().containsKey("Access-Control-Request-Method");
        if (corsPreflight) {
            return chain.filter(exchange);
        }
        if (path.equals("/api/v1/auth/login") || path.startsWith("/actuator/")) {
            return chain.filter(exchange);
        }

        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return unauthorized(exchange, "Missing bearer token");
        }
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .requireIssuer("school-management")
                    .build()
                    .parseSignedClaims(authorization.substring(7))
                    .getPayload();
            Object rolesValue = claims.get("roles");
            List<?> roleValues = rolesValue instanceof List<?> values ? values : List.of();
            String roles = roleValues.stream().map(Object::toString).reduce((a, b) -> a + "," + b).orElse("");

            ServerWebExchange trusted = exchange.mutate()
                    .request(request -> request.headers(headers -> {
                        headers.remove("X-User-ID");
                        headers.remove("X-User-Roles");
                        headers.remove("X-School-ID");
                        headers.remove("X-User-Email");
                        headers.set("X-User-ID", claims.getSubject());
                        headers.set("X-User-Roles", roles);
                        headers.set("X-School-ID", claims.get("schoolId", String.class));
                        headers.set("X-User-Email", claims.get("email", String.class));
                    }))
                    .build();
            return chain.filter(trusted);
        } catch (Exception exception) {
            return unauthorized(exchange, "Invalid or expired bearer token");
        }
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = ("{\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
