package com.yugo.gateway.filter;

import com.yugo.gateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class AuthFilter extends AbstractGatewayFilterFactory<AuthFilter.Config> {

    private static final String BLACKLIST_PREFIX = "blacklist:";

    private final JwtUtil jwtUtil;
    private final ReactiveRedisTemplate<String, String> blacklistRedisTemplate;

    public AuthFilter(JwtUtil jwtUtil,
                      @Qualifier("blacklistRedisTemplate") ReactiveRedisTemplate<String, String> blacklistRedisTemplate) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
        this.blacklistRedisTemplate = blacklistRedisTemplate;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            var request = exchange.getRequest();

            // Public device ingest: GPS trackers POST positions with a device key
            // (validated in yugo-tracking), not a user JWT.
            if (org.springframework.http.HttpMethod.POST.equals(request.getMethod())
                    && "/api/v1/tracking/positions".equals(request.getURI().getPath())) {
                return chain.filter(exchange);
            }

            String authHeader = request
                    .getHeaders()
                    .getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return unauthorized(exchange, "Missing or invalid Authorization header");
            }

            String token = authHeader.substring(7);

            Claims claims;
            try {
                claims = jwtUtil.extractClaims(token);
            } catch (Exception e) {
                log.warn("JWT validation failed: {}", e.getMessage());
                return unauthorized(exchange, "Token expired or invalid");
            }

            String userId   = claims.getSubject();
            String userRole = claims.get("role", String.class);
            String orgId    = claims.get("org_id", String.class);

            return blacklistRedisTemplate.hasKey(BLACKLIST_PREFIX + token)
                    .defaultIfEmpty(false)
                    .flatMap(isBlacklisted -> {
                        if (isBlacklisted) {
                            return unauthorized(exchange, "Token has been revoked");
                        }
                        return chain.filter(mutate(exchange, userId, userRole, orgId));
                    })
                    .onErrorResume(ex -> {
                        // Redis unavailable — fail-open, same policy as yugo-auth
                        log.warn("Redis blacklist check failed, allowing through: {}", ex.getMessage());
                        return chain.filter(mutate(exchange, userId, userRole, orgId));
                    });
        };
    }

    private ServerWebExchange mutate(ServerWebExchange exchange, String userId,
                                     String userRole, String orgId) {
        return exchange.mutate()
                .request(r -> r.headers(headers -> {
                    // set() replaces anything the client sent, so identity always comes
                    // from the verified token and never from a spoofed request header.
                    headers.set("X-User-Id",   userId);
                    headers.set("X-User-Role", userRole);
                    if (orgId != null && !orgId.isBlank()) {
                        headers.set("X-Org-ID", orgId);
                    } else {
                        headers.remove("X-Org-ID");
                    }
                }))
                .build();
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().set("X-Auth-Error", message);
        return exchange.getResponse().setComplete();
    }

    public static class Config {}
}
