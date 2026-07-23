package com.example.apigatewayauthratelimiting.filter;

import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@Order(1)
public class RateLimitFilter implements GlobalFilter {

    private final RedisTemplate<String, String> redisTemplate;

    private static final int LIMIT = 5;

    public RateLimitFilter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }


    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             GatewayFilterChain chain) {

        String ip =
                exchange.getRequest()
                        .getRemoteAddress()
                        .getAddress()
                        .getHostAddress();


        String key = "rate_limit:" + ip;


        Long count = redisTemplate.opsForValue()
                .increment(key);


        if (count == 1) {
            redisTemplate.expire(
                    key,
                    Duration.ofSeconds(60)
            );
        }


        if (count > LIMIT) {

            exchange.getResponse()
                    .setStatusCode(
                            HttpStatus.TOO_MANY_REQUESTS
                    );

            return exchange.getResponse()
                    .setComplete();
        }


        return chain.filter(exchange);
    }
}