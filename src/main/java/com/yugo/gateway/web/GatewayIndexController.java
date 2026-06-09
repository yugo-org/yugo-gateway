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
        exchange.getResponse().setStatusCode(HttpStatus.PERMANENT_REDIRECT);
        exchange.getResponse().getHeaders().setLocation(URI.create("/actuator"));
        return exchange.getResponse().setComplete();
    }
}
