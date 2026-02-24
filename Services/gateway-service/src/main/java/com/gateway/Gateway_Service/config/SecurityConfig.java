package com.gateway.Gateway_Service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@Slf4j
public class SecurityConfig {

    private static final String[] PUBLIC_ROUTES = {
            "/actuator/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/favicon.ico",
            "/auth/**",
            "/api/v1/auth/**",
            "/api/v1/public/**"
    };

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Stateless
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())

                .authorizeExchange(exchange -> exchange
                        .pathMatchers(PUBLIC_ROUTES).permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/users/me").authenticated()
                        // Match both the list endpoint and subpaths
                        .pathMatchers(HttpMethod.GET, "/api/v1/users", "/api/v1/users/**")
                        .hasAnyRole("ADMIN", "INSTRUCTOR", "ROOT_ADMIN")

                        .pathMatchers(HttpMethod.POST, "/api/v1/users", "/api/v1/users/**")
                        .hasRole("ROOT_ADMIN")

                        .pathMatchers("/api/**").authenticated()
                        .anyExchange().denyAll()
                )


                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )

                // ✅ INLINE exception handling (NO ServerAuthenticationEntryPoint)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((exchange, ex1) -> {
                            var response = exchange.getResponse();
                            response.setStatusCode(HttpStatus.UNAUTHORIZED);
                            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

                            Map<String, Object> body = Map.of(
                                    "timestamp", Instant.now().toString(),
                                    "status", 401,
                                    "error", "Unauthorized",
                                    "message", ex1.getMessage(),
                                    "path", exchange.getRequest().getPath().value()
                            );

                            byte[] bytes;
                            try {
                                bytes = new ObjectMapper().writeValueAsBytes(body);
                            } catch (Exception e) {
                                bytes = "{\"error\":\"Unauthorized\"}".getBytes();
                            }

                            DataBuffer buffer = response.bufferFactory().wrap(bytes);
                            return response.writeWith(Mono.just(buffer));
                        })

                        .accessDeniedHandler((exchange, ex2) -> {
                            var response = exchange.getResponse();
                            response.setStatusCode(HttpStatus.FORBIDDEN);
                            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

                            Map<String, Object> body = Map.of(
                                    "timestamp", Instant.now().toString(),
                                    "status", 403,
                                    "error", "Forbidden",
                                    "message", "Access denied",
                                    "path", exchange.getRequest().getPath().value()
                            );

                            byte[] bytes;
                            try {
                                bytes = new ObjectMapper().writeValueAsBytes(body);
                            } catch (Exception e) {
                                bytes = "{\"error\":\"Forbidden\"}".getBytes();
                            }

                            DataBuffer buffer = response.bufferFactory().wrap(bytes);
                            return response.writeWith(Mono.just(buffer));
                        })

                )

                .headers(headers -> headers
                        .frameOptions(ServerHttpSecurity.HeaderSpec.FrameOptionsSpec::disable)
                        .cache(ServerHttpSecurity.HeaderSpec.CacheSpec::disable)
                )

                .build();
    }

    /* ================= JWT → ROLES ================= */

    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

    /* ================= CORS ================= */

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:8082"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

/* ================= KEYCLOAK ROLE CONVERTER ================= */
@Slf4j
class KeycloakRealmRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    @SuppressWarnings("unchecked")
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<String> roles = new HashSet<>();

            // Log the full JWT claims
            log.debug("JWT Claims: {}", jwt.getClaims());

            // Realm roles
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            if (realmAccess != null && realmAccess.containsKey("roles")) {
                roles.addAll((Collection<String>) realmAccess.get("roles"));
            }

            // Log the realm roles
            log.debug("Realm Roles: {}", roles);

            // Client roles (optional)
            Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
            if (resourceAccess != null && resourceAccess.containsKey("user-service")) {
                Map<String, Object> clientRolesMap = (Map<String, Object>) resourceAccess.get("user-service");
                if (clientRolesMap.containsKey("roles")) {
                    roles.addAll((Collection<String>) clientRolesMap.get("roles"));
                }
            }

            // Log the client roles (if any)
            log.debug("Client Roles: {}", roles);

            // Convert to GrantedAuthority
            Collection<GrantedAuthority> authorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                    .collect(Collectors.toList());

            // Log the final authorities
            log.debug("Granted Authorities: {}", authorities);

            return authorities;
        }
    }
