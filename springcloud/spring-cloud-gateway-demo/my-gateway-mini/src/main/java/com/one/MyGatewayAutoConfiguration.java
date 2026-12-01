package com.one;

import com.one.filter.*;
import com.one.route.MyRouteDefinitionRouteLocator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration
public class MyGatewayAutoConfiguration {

    @Bean
    public MyGatewayHandlerMapping myGatewayHandlerMapping(MyWebHandler webHandler,
                                                           MyRouteDefinitionRouteLocator routeLocator) {
        return new MyGatewayHandlerMapping(webHandler, routeLocator);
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

    @Bean
    public MyLoadBalancerClientFilter myLoadBalancerClientFilter(LoadBalancerClientFactory loadBalancerClientFactory) {
        return new MyLoadBalancerClientFilter(loadBalancerClientFactory);
    }

    @Bean
    public MyRouteDefinitionRouteLocator myRouteDefinitionRouteLocator() {
        return new MyRouteDefinitionRouteLocator();
    }
}
