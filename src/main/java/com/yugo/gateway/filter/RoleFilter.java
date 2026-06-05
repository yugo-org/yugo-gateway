package com.yugo.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class RoleFilter extends AbstractGatewayFilterFactory<RoleFilter.Config> {

    public RoleFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String userRole = exchange.getRequest()
                    .getHeaders()
                    .getFirst("X-User-Role");

            // X-User-Role is set by AuthFilter — if missing, AuthFilter wasn't applied first
            if (userRole == null) {
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            if (config.getRequiredRoles().contains(userRole)) {
                return chain.filter(exchange);
            }

            log.warn("Access denied for role {} on {}", userRole,
                    exchange.getRequest().getPath());
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        };
    }

    @Override
    public List<String> shortcutFieldOrder() {
        // Allows YAML shorthand: - RoleFilter=ADMIN,CONDUCTOR
        return List.of("roles");
    }

    public static class Config {
        private String roles;

        public List<String> getRequiredRoles() {
            return Arrays.asList(roles.split(","));
        }

        public void setRoles(String roles) { this.roles = roles; }
    }
}