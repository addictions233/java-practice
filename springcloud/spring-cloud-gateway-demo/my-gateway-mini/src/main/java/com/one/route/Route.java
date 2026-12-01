package com.one.route;

import com.one.filter.GatewayFilter;
import lombok.Data;
import org.springframework.core.Ordered;
import org.springframework.web.server.ServerWebExchange;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Data
public class Route implements Ordered {

    private String id;

    private URI uri;

    private int order;

    /**
     * 断言器
     */
    private Predicate<ServerWebExchange> predicate;

    /**
     * 应用级别的过滤器
     */
    private List<GatewayFilter> gatewayFilters;

    private Map<String, Object> metadata;

    @Override
    public int getOrder() {
        return order;
    }
}
