package com.one.route;

import org.springframework.web.server.ServerWebExchange;

import java.util.function.Predicate;

public class MyGatewayPredicate implements Predicate<ServerWebExchange> {

    @Override
    public boolean test(ServerWebExchange serverWebExchange) {
        // TODO 这里要根据请求判断断言是否满足
        return true;
    }
}
