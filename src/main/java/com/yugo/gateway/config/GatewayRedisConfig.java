package com.yugo.gateway.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;


@Configuration
public class GatewayRedisConfig {

    /**
     * Separate connection to Redis DB 0 — the same database yugo-auth writes
     * blacklist entries to. The gateway's default Redis connection (DB 5) is used
     * by Spring Cloud Gateway's rate limiter and must stay separate.
     */
    @Bean("blacklistConnectionFactory")
    LettuceConnectionFactory blacklistConnectionFactory(
            @Value("${spring.data.redis.host}") String host,
            @Value("${spring.data.redis.port}") int port) {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(host, port);
        config.setDatabase(0);
        return new LettuceConnectionFactory(config);
    }

    @Bean("blacklistRedisTemplate")
    public ReactiveRedisTemplate<String, String> blacklistRedisTemplate(
            @Qualifier("blacklistConnectionFactory")
            LettuceConnectionFactory factory) {

        return new ReactiveRedisTemplate<>(
                factory,
              
                org.springframework.data.redis.serializer.RedisSerializationContext
                        .<String, String>newSerializationContext(
                                org.springframework.data.redis.serializer.RedisSerializer.string())
                        .value(org.springframework.data.redis.serializer.RedisSerializer.string())
                        .build()
        );
    }
}
