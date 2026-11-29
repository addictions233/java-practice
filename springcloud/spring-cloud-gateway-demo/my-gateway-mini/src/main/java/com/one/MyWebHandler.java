package com.one;

import com.one.filter.GatewayFilter;
import com.one.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebHandler;
import reactor.core.publisher.Mono;

import java.util.List;

public class MyWebHandler implements WebHandler {

    private List<GatewayFilter> gatewayFilters;

    public MyWebHandler(List<GatewayFilter> gatewayFilters) {
        this.gatewayFilters = gatewayFilters;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange) {
        // 处理请求
        // GatewayFilter Chain

        System.out.println("接收到了请求:" + exchange);

        // 使用 FilterChain 来执行过滤器链
        return new DefaultGatewayFilterChain(gatewayFilters).filter(exchange);
    }

    private static class DefaultGatewayFilterChain implements GatewayFilterChain {

        private final int index;

        private final List<GatewayFilter> filters;

        DefaultGatewayFilterChain(List<GatewayFilter> filters) {
            this.filters = filters;
            this.index = 0;
        }

        private DefaultGatewayFilterChain(DefaultGatewayFilterChain parent, int index) {
            this.filters = parent.getFilters();
            this.index = index;
        }

        public List<GatewayFilter> getFilters() {
            return filters;
        }

        @Override
        public Mono<Void> filter(ServerWebExchange exchange) {
            return Mono.defer(() -> {
                if (this.index < filters.size()) {
                    GatewayFilter filter = filters.get(this.index);
                    DefaultGatewayFilterChain chain = new DefaultGatewayFilterChain(this,
                            this.index + 1);
                    return filter.filter(exchange, chain);
                }
                else {
                    return Mono.empty(); // complete
                }
            });
        }

    }
}
