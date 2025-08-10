package com.microservice.gateway.filter;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.time.Duration;
import reactor.core.scheduler.Schedulers;

@Component
@Slf4j
public class JwtAuthenticationFilter implements GatewayFilter {

    @Value("${security.jwt.secret-key:mySecretKeyThatIsLongEnoughForHS256AlgorithmWithAtLeast32Characters}")
    private String secretKey;
    
    @Value("${microservices.auth.url:http://localhost:8081}")
    private String authServiceUrl;

    private final WebClient webClient;

    public JwtAuthenticationFilter() {
        this.webClient = WebClient.builder().build();
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        log.info("Processing request to: {}", request.getPath().value());
        
        // Verificar si la ruta requiere autenticación
        if (isSecuredPath(request.getPath().value())) {
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            
            log.info("Auth header present: {}", authHeader != null);
            
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Missing or invalid Authorization header");
                return handleUnauthorized(exchange);
            }
            
            String token = authHeader.substring(7);
            log.info("Extracted token (first 20 chars): {}...", token.substring(0, Math.min(20, token.length())));
            
            // Solo validar localmente el token
            return validateTokenLocally(token)
                .flatMap(isValid -> {
                    if (isValid) {
                        log.info("Token is valid, adding user info to request");
                        return addUserInfoToRequest(exchange, token, chain);
                    } else {
                        log.warn("Token validation failed");
                        return handleUnauthorized(exchange);
                    }
                })
                .onErrorResume(throwable -> {
                    log.error("Error validating token: {}", throwable.getMessage());
                    return handleUnauthorized(exchange);
                });
        }
        
        log.info("Request to {} is public, skipping authentication", request.getPath().value());
        return chain.filter(exchange);
    }

    private boolean isSecuredPath(String path) {
        List<String> publicPaths = Arrays.asList(
            "/api/auth/login",
            "/api/auth/register", 
            "/api/auth/refresh",
            "/api/auth/introspect",
            "/api/auth/jwks",
            "/actuator",
            "/fallback"
        );
        
        boolean isPublic = publicPaths.stream().anyMatch(path::startsWith);
        log.info("Path {} is public: {}", path, isPublic);
        return !isPublic;
    }

    // Solo validación local del token
    private Mono<Boolean> validateTokenLocally(String token) {
        return Mono.fromCallable(() -> {
            try {
                byte[] keyBytes = Decoders.BASE64.decode(secretKey);
                Key key = Keys.hmacShaKeyFor(keyBytes);
                
                Claims claims = Jwts.parser()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
                
                // Verificar si el token ha expirado
                Date expiration = claims.getExpiration();
                boolean isExpired = expiration.before(new Date());
                
                log.info("Token validation - Subject: {}, Expired: {}", claims.getSubject(), isExpired);
                
                return !isExpired;
            } catch (Exception e) {
                log.error("Local token validation failed: {}", e.getMessage());
                return false;
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    
    private Mono<Void> addUserInfoToRequest(ServerWebExchange exchange, String token, GatewayFilterChain chain) {
        try {
            // Extraer información del token localmente para mejor performance
            Claims claims = extractClaims(token);
            String username = claims.getSubject();
            @SuppressWarnings("unchecked")
            List<String> roles = claims.get("roles", List.class);
            
            // ==================== AGREGAR USER ID ====================
            String userId = null;
            Object userIdClaim = claims.get("userId");
            if (userIdClaim != null) {
                userId = userIdClaim.toString();
            }
            // También podrías intentar obtenerlo con otros nombres de claim
            else {
                Object idClaim = claims.get("id");
                if (idClaim != null) {
                    userId = idClaim.toString();
                }
            }
            
            log.info("Adding user info to request - Username: {}, Roles: {}, UserId: {}", 
                    username, roles, userId);
            
            // Agregar headers con información del usuario
            ServerHttpRequest.Builder requestBuilder = exchange.getRequest().mutate()
                .header("X-User-Email", username)
                .header("X-User-Roles", String.join(",", roles != null ? roles : Arrays.asList()));
            
            // Solo agregar X-User-ID si existe en el token
            if (userId != null) {
                requestBuilder.header("X-User-ID", userId);
            }
            
            ServerHttpRequest modifiedRequest = requestBuilder.build();
            
            ServerWebExchange modifiedExchange = exchange.mutate()
                .request(modifiedRequest)
                .build();
            
            return chain.filter(modifiedExchange);
        } catch (Exception e) {
            log.error("Error extracting user info from token: {}", e.getMessage());
            return handleUnauthorized(exchange);
        }
    }

    private Claims extractClaims(String token) {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        Key key = Keys.hmacShaKeyFor(keyBytes);
        
        return Jwts.parser()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    private Mono<Void> handleUnauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        
        String errorResponse = "{\"error\":\"Unauthorized\",\"message\":\"Token inválido o faltante\"}";
        DataBuffer buffer = response.bufferFactory().wrap(errorResponse.getBytes(StandardCharsets.UTF_8));
        
        return response.writeWith(Mono.just(buffer));
    }
}