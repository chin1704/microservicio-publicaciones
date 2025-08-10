package com.microservice.auth.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class GatewayAuthenticationFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // Leer headers enviados por el Gateway
        String userEmail = request.getHeader("X-User-Email");
        String userRoles = request.getHeader("X-User-Roles");
        String userId = request.getHeader("X-User-ID");
        
        log.debug("Gateway headers - Email: {}, Roles: {}, UserId: {}", userEmail, userRoles, userId);
        
        if (userEmail != null && userRoles != null) {
            log.info("Setting authentication from gateway headers - User: {}", userEmail);
            
            // Convertir roles a authorities
            List<SimpleGrantedAuthority> authorities;
            if (userRoles.trim().isEmpty()) {
                authorities = Collections.emptyList();
            } else {
                authorities = Arrays.stream(userRoles.split(","))
                    .map(String::trim)
                    .filter(role -> !role.isEmpty())
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
            }
            
            // Crear authentication con la información del gateway
            UsernamePasswordAuthenticationToken auth = 
                new UsernamePasswordAuthenticationToken(userEmail, null, authorities);
            
            if (userId != null && !userId.trim().isEmpty()) {
                auth.setDetails(userId);
            }
            
            // Establecer en SecurityContext
            SecurityContextHolder.getContext().setAuthentication(auth);
            
            log.info("Authentication set - User: {}, Authorities: {}, UserId: {}", 
                    userEmail, authorities, userId);
        } else {
            log.debug("No gateway auth headers found for path: {}", request.getRequestURI());
        }
        
        filterChain.doFilter(request, response);
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        
        // No aplicar filtro en rutas públicas
        boolean isPublic = path.equals("/api/auth/login") || 
                          path.equals("/api/auth/register") ||
                          path.startsWith("/api/auth/refresh") ||
                          path.startsWith("/actuator");
        
        log.debug("Path {} is public: {}", path, isPublic);
        return isPublic;
    }
    
    @Override
    public void destroy() {
        SecurityContextHolder.clearContext();
    }
}