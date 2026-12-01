package com.one.route;

import reactor.core.publisher.Flux;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * 读取 所有的路由服务配置, 保存在集合中
 */
public class MyRouteDefinitionRouteLocator implements RouteLocator {
    @Override
    public Flux<Route> getRoutes() {
        // 定义下游服务的路由器
        Route route1 = new Route();
        route1.setId("user-service");
        try {
            route1.setUri(new URI("lb://user-service"));
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        route1.setPredicate(new MyGatewayPredicate());

        Route route2 = new Route();
        route2.setId("auth-service");
        try {
            route2.setUri(new URI("lb://auth-service"));
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        route2.setPredicate(new MyGatewayPredicate());

        return Flux.just(route1, route2);
    }
}
