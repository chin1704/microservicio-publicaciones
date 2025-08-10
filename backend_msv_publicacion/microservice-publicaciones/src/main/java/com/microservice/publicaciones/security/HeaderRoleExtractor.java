package com.microservice.publicaciones.security;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class HeaderRoleExtractor {
    
    public boolean hasRole(HttpServletRequest request, String role) {
        String userRoles = request.getHeader("X-User-Roles");
        if (userRoles == null) {
            return false;
        }
        
        // Asumiendo que los roles vienen separados por comas: "ROLE_AUTOR,ROLE_ADMIN"
        return Arrays.asList(userRoles.split(","))
                     .contains(role);
    }
    
    public boolean hasAnyRole(HttpServletRequest request, String... roles) {
        String userRoles = request.getHeader("X-User-Roles");
        if (userRoles == null) {
            return false;
        }
        
        List<String> userRolesList = Arrays.asList(userRoles.split(","));
        return Arrays.stream(roles)
                     .anyMatch(userRolesList::contains);
    }
    
    public String getCurrentUserEmail(HttpServletRequest request) {
        return request.getHeader("X-User-Email");
    }
    
    public UUID getCurrentUserId(HttpServletRequest request) {
        String userIdStr = request.getHeader("X-User-ID");
        
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            throw new IllegalStateException("El header X-User-ID está ausente o vacío");
        }
        
        try {
            return UUID.fromString(userIdStr.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Formato de UUID inválido en el header X-User-ID: " + userIdStr, e);
        }
    }
}