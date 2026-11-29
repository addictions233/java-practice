package com.one.filter;

import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

public class MyFirstGatewayFilter implements GatewayFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        System.out.println("my first filter execute..");
        // 执行下一个过滤器
        return chain.filter(exchange);
    }
}
