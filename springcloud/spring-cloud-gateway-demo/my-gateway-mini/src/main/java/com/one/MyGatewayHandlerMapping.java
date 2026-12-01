package com.one;

import com.one.route.RouteLocator;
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

    private RouteLocator routeLocator;

    public MyGatewayHandlerMapping(WebHandler webHandler, RouteLocator routeLocator) {
        this.webHandler = webHandler;
        this.routeLocator = routeLocator;
    }

    @Override
    public Mono<Object> getHandler(ServerWebExchange exchange) {
        // 使用 路由器 找到匹配规则的 下游服务
        return routeLocator.getRoutes()
                .filter(route -> route.getPredicate().test(exchange))
                .next()
                .map(route -> {
                    exchange.getAttributes().put("gatewayRoute", route);
                    // 使用自定义的 webHandler 处理请求
                    return webHandler;
                });
    }

    @Override
    public int getOrder() {
        // 必须优先级要高于系统自带的其他的HandlerMapping, 才能用我们自己的处理请求
        return -3;
    }
}
