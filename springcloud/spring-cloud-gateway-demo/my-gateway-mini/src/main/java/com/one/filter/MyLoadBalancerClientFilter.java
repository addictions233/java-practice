package com.one.filter;

import com.one.route.Route;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.DefaultRequest;
import org.springframework.cloud.client.loadbalancer.LoadBalancerUriTools;
import org.springframework.cloud.client.loadbalancer.RequestData;
import org.springframework.cloud.client.loadbalancer.RequestDataContext;
import org.springframework.cloud.loadbalancer.core.ReactorServiceInstanceLoadBalancer;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;

public class MyLoadBalancerClientFilter implements GatewayFilter{

    /**
     * 进行负载均衡的 LoadBalancer 客户端
     */
    private LoadBalancerClientFactory clientFactory;

    public MyLoadBalancerClientFilter(LoadBalancerClientFactory clientFactory) {
        this.clientFactory = clientFactory;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Route gatewayRoute = exchange.getRequiredAttribute("gatewayRoute");

        DefaultRequest<RequestDataContext> lbRequest = new DefaultRequest<>(new RequestDataContext(
                new RequestData(exchange.getRequest(), exchange.getAttributes())));

        return clientFactory.getInstance(gatewayRoute.getUri().getHost(), ReactorServiceInstanceLoadBalancer.class).choose(lbRequest).doOnNext(response -> {
            ServiceInstance retrievedInstance = response.getServer();

            URI uri = exchange.getRequest().getURI();

            URI requestUrl = LoadBalancerUriTools.reconstructURI(retrievedInstance, uri);

            exchange.getAttributes().put("gatewayRequestUrl", requestUrl);
        }).then(chain.filter(exchange));
    }
}
