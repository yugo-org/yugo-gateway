package com.yugo.gateway.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;

@Controller
public class GatewayIndexController {

    @GetMapping("/")
    public Mono<Void> index(ServerWebExchange exchange) {
        return redirect(exchange, "/actuator");
    }

    @GetMapping("/api-docs")
    public Mono<Void> apiDocsUi(ServerWebExchange exchange) {
        return redirect(exchange, "/docs");
    }

    private Mono<Void> redirect(ServerWebExchange exchange, String location) {
        exchange.getResponse().setStatusCode(HttpStatus.PERMANENT_REDIRECT);
        exchange.getResponse().getHeaders().setLocation(URI.create(location));
        return exchange.getResponse().setComplete();
    }
}
