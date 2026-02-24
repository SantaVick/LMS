package com.gateway.Gateway_Service.filter;

import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import reactor.core.publisher.Mono;

import java.security.Principal;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                // USER SERVICE
                .route("user-service", r -> r.path("/api/v1/users/**", "/api/v1/auth/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("userCB")
                                .setFallbackUri("forward:/fallback/user")))
                        .uri("lb://USER-SERVICE"))

                // ASSESSMENT SERVICE
                .route("assessment-service", r -> r.path("/api/assessments/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("assessmentCB")
                                .setFallbackUri("forward:/fallback/assessment")))
                        .uri("lb://ASSESSMENT-SERVICE"))

                // COURSE SERVICE
                .route("course-service", r -> r.path("/courses/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("courseCB")
                                .setFallbackUri("forward:/fallback/course")))
                        .uri("lb://COURSE-SERVICE"))

                // DISCUSSION SERVICE
                .route("discussion-service", r -> r.path("/api/forums/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("discussionCB")
                                .setFallbackUri("forward:/fallback/discussion")))
                        .uri("lb://DISCUSSION-SERVICE"))

                // NOTIFICATION SERVICE
                .route("notification-service", r -> r.path("/api/v1/notifications/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("notificationCB")
                                .setFallbackUri("forward:/fallback/notification")))
                        .uri("lb://NOTIFICATION-SERVICE"))

                // ANALYTICS SERVICE
                .route("analytics-service", r -> r.path("/analytics/**")
                        .filters(f -> f.circuitBreaker(c -> c
                                .setName("analyticsCB")
                                .setFallbackUri("forward:/fallback/analytics")))
                        .uri("lb://ANALYTICS-SERVICE"))

                .build();
    }
}
