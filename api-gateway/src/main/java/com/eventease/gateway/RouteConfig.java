
package com.eventease.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {

        return builder.routes()

                .route("booking-service", r -> r
                        .path("/api/bookings/**")
                        .uri("lb://BOOKING-SERVICE"))

                .route("event-service", r -> r
                        .path("/api/events/**")
                        .uri("lb://EVENT-SERVICE"))

                .route("payment-service", r -> r
                        .path("/api/payments/**")
                        .uri("lb://PAYMENT-SERVICE"))

                // Ticket Service Route
                .route("ticket-service", r -> r
                        .path("/api/tickets/**")
                        .uri("lb://BOOKING-SERVICE"))

                .build();
    }
}
