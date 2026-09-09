package com.ecommerce.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

@Configuration
public class GatewayConfig {

    @Value("${gateway.services.product-url}")
    private String productServiceUrl;

    @Value("${gateway.services.order-url}")
    private String orderServiceUrl;

    @Value("${gateway.services.auth-url}")
    private String authServiceUrl;

    @Bean
    public RouterFunction<ServerResponse> catalogRoutes() {
        return route("product-service")
                .route(path("/api/products"), http())
                .route(path("/api/products/**"), http())
                .route(path("/api/categories"), http())
                .route(path("/api/categories/**"), http())
                .route(path("/api/brands"), http())
                .route(path("/api/brands/**"), http())
                .filter(uri(productServiceUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orderRoutes() {
        return route("order-service")
                .route(path("/api/cart"), http())
                .route(path("/api/cart/**"), http())
                .route(path("/api/orders"), http())
                .route(path("/api/orders/**"), http())
                .filter(uri(orderServiceUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> authRoutes() {
        return route("auth-service")
                .route(path("/api/auth"), http())
                .route(path("/api/auth/**"), http())
                .filter(uri(authServiceUrl))
                .build();
    }
}
