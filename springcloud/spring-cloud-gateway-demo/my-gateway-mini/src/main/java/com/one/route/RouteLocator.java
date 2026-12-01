package com.one.route;

import reactor.core.publisher.Flux;

public interface RouteLocator {

    Flux<Route> getRoutes();
}
