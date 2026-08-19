package com.shop.ai.gateway.app.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Value("${shopai.services.identity}")
    private String identityService;

    @Value("${shopai.services.catalog}")
    private String catalogService;


    @Bean
    RouteLocator routeLocator(RouteLocatorBuilder builder) {

        return builder.routes()

                // routes ms-identity
                .route("identity-auth", route -> route
                        .path("/api/v1/auth/**")
                        .uri(identityService))

                .route("identity-users", route -> route
                        .path("/api/v1/user/**")
                        .uri(identityService))


                // routes ms-catalog
                .route("catalog-categories", route -> route
                        .path("/api/v1/categories/**")
                        .uri(catalogService))

                .route("catalog-products", route -> route
                        .path("/api/v1/products/**")
                        .uri(catalogService))
                .route("catalog-images", route -> route
                        .path("/api/v1/images/**")
                        .uri(catalogService))
                .route("catalog-dashboard", route -> route
                        .path("/api/v1/dashboard/**")
                        .uri(catalogService))
                .build();
    }
}
