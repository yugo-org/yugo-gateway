package com.yugo.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.cloud.gateway.support.ShortcutConfigurable.ShortcutType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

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

            if (config.getRoles().contains(userRole)) {
                return chain.filter(exchange);
            }

            log.warn("Access denied for role {} on {}", userRole,
                    exchange.getRequest().getPath());
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        };
    }

    // GATHER_LIST collects ALL comma-separated values into `roles`. Without this the
    // default shortcut keeps only the first role, so a rule like `RoleFilter=ADMIN,OPERATOR`
    // silently enforced ADMIN only.
    @Override
    public ShortcutType shortcutType() {
        return ShortcutType.GATHER_LIST;
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return List.of("roles");
    }

    public static class Config {
        private List<String> roles = List.of();

        public List<String> getRoles() {
            return roles;
        }

        public void setRoles(List<String> roles) {
            this.roles = roles;
        }
    }
}
