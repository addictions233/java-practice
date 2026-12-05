package com.one.predicate;

import lombok.Data;
import org.springframework.cloud.gateway.handler.predicate.RoutePredicateFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.function.Predicate;

/**
 * 自定义断言匹配器
 */
@Component
public class MyRoutePredicateFactory implements RoutePredicateFactory<MyRoutePredicateFactory.MyPredicateConfig> {


    /**
     * 生成 Predicate 断言对象
     * @param config 配置信息
     * @return Predicate
     */
    @Override
    public Predicate<ServerWebExchange> apply(MyPredicateConfig config) {
        return new Predicate<ServerWebExchange>() {
            @Override
            public boolean test(ServerWebExchange serverWebExchange) {
                String url = serverWebExchange.getRequest().getURI().toString();
                return url.startsWith(config.prefix);
            }
        };
    }

    @Data
    public static class MyPredicateConfig {
        private String prefix;
    }
}
