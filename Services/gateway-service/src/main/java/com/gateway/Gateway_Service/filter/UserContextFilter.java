package com.gateway.Gateway_Service.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class UserContextFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMap(authentication -> {
                    ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate();

                    if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
                        String userId = jwt.getSubject();
                        String email = jwt.getClaimAsString("email");
                        String username = jwt.getClaimAsString("preferred_username");
                        List<String> roles = extractRoles(jwt);

                        requestBuilder.header("X-User-Id", userId);
                        if (email != null) requestBuilder.header("X-User-Email", email);
                        requestBuilder.header("X-User-Name", username != null ? username : "");
                        requestBuilder.header("X-User-Roles", String.join(",", roles));

                        // Store in exchange attributes
                        exchange.getAttributes().put("X-User-Id", userId);
                        exchange.getAttributes().put("X-User-Roles", roles);
                    }

                    return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    private List<String> extractRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) realmAccess.get("roles");
            return roles;
        }
        return List.of();
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 1;
    }
}