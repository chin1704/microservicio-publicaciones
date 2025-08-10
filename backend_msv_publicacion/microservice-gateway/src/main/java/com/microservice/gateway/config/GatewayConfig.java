package com.microservice.gateway.config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import com.microservice.gateway.filter.JwtAuthenticationFilter;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

@Slf4j
@Configuration
@EnableConfigurationProperties
public class GatewayConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("auth-login", r -> r
                .path("/api/login", "/api/register") 
                .filters(f -> f
                    .circuitBreaker(config -> config
                        .setName("auth-service-cb")
                        .setFallbackUri("forward:/fallback/auth"))
                )
                .uri("lb://msvc-auth")
            )
            

            .route("autores-service", r -> r
                .path("/api/autor/**")
                .filters(f -> f
                    .filter(jwtAuthenticationFilter) 
                    .circuitBreaker(config -> config
                        .setName("autores-service-cb")
                        .setFallbackUri("forward:/fallback/autores"))
                    .requestRateLimiter(config -> config
                        .setRateLimiter(redisRateLimiter())
                        .setKeyResolver(userKeyResolver()))
                )
                .uri("lb://msvc-auth")
            )
            
            // Rutas protegidas de publicaciones
            .route("publicaciones-service", r -> r
                .path("/api/publicaciones/**", "/api/revisiones/**")
                .filters(f -> f
                    .filter(jwtAuthenticationFilter) // CON filtro JWT
                    .circuitBreaker(config -> config
                        .setName("publicaciones-service-cb")
                        .setFallbackUri("forward:/fallback/publicaciones"))
                    .requestRateLimiter(config -> config
                        .setRateLimiter(redisRateLimiter())
                        .setKeyResolver(userKeyResolver()))
                )
                .uri("lb://msvc-publicaciones") 
            )
            
            // Otras rutas protegidas de auth (PERO SIN /api/autor/**)
            .route("auth-service-protected", r -> r
                .path("/api/**") // Resto de rutas auth
                .and().not(p -> p.path("/api/autor/**")) 
                .and().not(p -> p.path("/api/publicaciones/**"))
                .and().not(p -> p.path("/api/revisiones/**")) 
                .filters(f -> f
                    .filter(jwtAuthenticationFilter) // CON filtro JWT
                    .circuitBreaker(config -> config
                        .setName("auth-service-cb")
                        .setFallbackUri("forward:/fallback/auth"))
                    .requestRateLimiter(config -> config
                        .setRateLimiter(redisRateLimiter())
                        .setKeyResolver(userKeyResolver()))
                )
                .uri("lb://msvc-auth")
            )
            .build();
    }

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10, 20, 1);
    }

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userEmail = exchange.getRequest().getHeaders().getFirst("X-User-Email");
            return Mono.just(userEmail != null ? userEmail : "anonymous");
        };
    }

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOriginPatterns(Arrays.asList("*"));
        corsConfig.setMaxAge(3600L);
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        corsConfig.setAllowedHeaders(Arrays.asList("*"));
        corsConfig.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);

        return new CorsWebFilter(source);
    }

    @Bean
    public GlobalFilter customGlobalPreFilter() {
        return (exchange, chain) -> {
            log.info("Pre-filter: Request {} {}", 
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI());
            
            ServerHttpRequest request = exchange.getRequest().mutate()
                .header("X-Request-ID", UUID.randomUUID().toString())
                .header("X-Timestamp", Instant.now().toString())
                .build();

            return chain.filter(exchange.mutate().request(request).build());
        };
    }

    @Bean
    public GlobalFilter customGlobalPostFilter() {
        return (exchange, chain) -> {
            return chain.filter(exchange).then(Mono.fromRunnable(() -> {
                log.info("Post-filter: Response status {}", 
                    exchange.getResponse().getStatusCode());
            }));
        };
    }
}