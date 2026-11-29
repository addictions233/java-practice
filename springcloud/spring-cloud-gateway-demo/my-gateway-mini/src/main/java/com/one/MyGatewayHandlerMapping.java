package com.one;

import jakarta.annotation.Resource;
import org.springframework.core.Ordered;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebHandler;
import reactor.core.publisher.Mono;


/**
 * 自定义 HandlerMapping
 */
public class MyGatewayHandlerMapping implements HandlerMapping, Ordered {
    private WebHandler webHandler;

    public MyGatewayHandlerMapping(WebHandler webHandler) {
        this.webHandler = webHandler;
    }

    @Override
    public Mono<Object> getHandler(ServerWebExchange exchange) {
        // 使用自定义的 webHandler 处理请求
        return Mono.just(webHandler);
    }

    @Override
    public int getOrder() {
        // 必须优先级要高于系统自带的其他的HandlerMapping, 才能用我们自己的处理请求
        return -3;
    }
}
