package com.gateway.Gateway_Service.filter;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

import java.security.Principal;
import java.util.Objects;

@Configuration
public class RateLimiterConfig {

    /**
     * Rate limiter for authenticated users (by user ID)
     */
    @Bean
    @Primary
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // Try to get user ID from authenticated user
            return exchange.getPrincipal()
                    .map(Principal::getName)
                    .switchIfEmpty(Mono.just("anonymous"))
                    .map(userId -> {
                        // Add IP address as suffix for anonymous users
                        if ("anonymous".equals(userId)) {
                            String ip = Objects.requireNonNullElse(
                                    exchange.getRequest().getRemoteAddress(),
                                    exchange.getRequest().getLocalAddress()
                            ).getAddress().getHostAddress();
                            return "anonymous-" + ip;
                        }
                        return "user-" + userId;
                    });
        };
    }

    /**
     * Rate limiter for IP-based limiting (for public endpoints)
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> Mono.just(
                Objects.requireNonNullElse(
                        exchange.getRequest().getRemoteAddress(),
                        exchange.getRequest().getLocalAddress()
                ).getAddress().getHostAddress()
        );
    }

    /**
     * Global Redis rate limiter configuration
     */
    @Bean
    @Primary
    public RedisRateLimiter defaultRateLimiter() {
        // replenishRate: tokens per second
        // burstCapacity: maximum burst
        // requestedTokens: tokens per request
        return new RedisRateLimiter(50, 100, 1);
    }

    /**
     * Strict rate limiter for authentication endpoints
     */
    @Bean
    public RedisRateLimiter authRateLimiter() {
        return new RedisRateLimiter(10, 20, 1);
    }

    /**
     * Per-service rate limiters
     */
    @Bean
    public RedisRateLimiter userServiceRateLimiter() {
        return new RedisRateLimiter(30, 60, 1);
    }

    @Bean
    public RedisRateLimiter courseServiceRateLimiter() {
        return new RedisRateLimiter(40, 80, 1);
    }

    @Bean
    public RedisRateLimiter assessmentServiceRateLimiter() {
        return new RedisRateLimiter(20, 40, 1);
    }
}

