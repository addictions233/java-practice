package com.one.route;


import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RouteLocator 是 Spring Cloud Gateway 中用于以编程方式（Java 代码）定义和加载路由规则的核心接口
 * 它替代了传统的 application.yml 配置文件方式，
 * 让开发者可以在代码中动态、灵活地配置网关的请求转发逻辑、断言（Predicate）和过滤器（Filter）
 */
@Configuration
public class RouteLocatorConfig {

    /**
     * 通常我们会注入 RouteLocatorBuilder 来创建一个 RouteLocator Bean
     * @param builder RouteLocatorBuilder
     * @return 路由器 RouteLocator
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 路由1: 路径匹配转发
                .route("user_service_route", r -> r.path("/api/users/**")
                        .filters(f -> f.stripPrefix(1)  // 去掉第一层路径 /api
                                .addRequestHeader("X-Gateway", "SpringCloud"))
                        .uri("lb:/user-service")) // 转换到注册中心的服务

                // 路由2: 基于请求头的路由
                .route("order_service_route", r -> r.header("X-Version", "v2")
                        .and().path("/api/orders/**")
                        .uri("http://localhost:8082"))
                .build();
    }
}
