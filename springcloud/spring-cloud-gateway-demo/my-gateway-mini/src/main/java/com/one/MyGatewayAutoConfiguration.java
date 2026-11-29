package com.one;

import com.one.filter.GatewayFilter;
import com.one.filter.MyFirstGatewayFilter;
import com.one.filter.MyNettyRoutingFilter;
import com.one.filter.MySecondGatewayFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration
public class MyGatewayAutoConfiguration {

    @Bean
    public MyGatewayHandlerMapping myGatewayHandlerMapping(MyWebHandler webHandler) {
        return new MyGatewayHandlerMapping(webHandler);
    }

    @Bean
    public MyWebHandler myWebHandler(@Autowired List<GatewayFilter> gatewayFilterList) {
        return new MyWebHandler(gatewayFilterList);
    }

    @Bean
    @Order(1)
    public GatewayFilter myFirstGatewayFilter() {
        return new MyFirstGatewayFilter();
    }

    @Bean
    @Order(2)
    public GatewayFilter mySecondGatewayFilter() {
        return new MySecondGatewayFilter();
    }

    @Bean
    @Order(3)
    public MyNettyRoutingFilter myNettyRoutingFilter() {
        return new MyNettyRoutingFilter();
    }
}
