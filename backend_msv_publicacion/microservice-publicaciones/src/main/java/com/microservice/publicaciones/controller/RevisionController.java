package com.microservice.publicaciones.controller;

import com.microservice.publicaciones.entities.Revision;
import com.microservice.publicaciones.enums.EstadoRevision;
import com.microservice.publicaciones.security.HeaderRoleExtractor;
import com.microservice.publicaciones.service.IPublicacionService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.UUID;

@RestController
@RequestMapping("/api/revisiones")
public class RevisionController {
    
    @Autowired
    private IPublicacionService publicacionService;
    
    @Autowired
    private HeaderRoleExtractor roleExtractor;
    
    @PostMapping("/crear")
    public ResponseEntity<?> crearRevision(@RequestParam UUID publicacionId, @RequestParam UUID revisorId, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_REVISOR", "ROLE_EDITOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol REVISOR, EDITOR o ADMIN");
        }
        
        return ResponseEntity.ok(publicacionService.crearRevision(publicacionId, revisorId));
    }
    
    @PutMapping("/{revisionId}")
    public ResponseEntity<?> actualizarRevision(
            @PathVariable UUID revisionId,
            @RequestParam String comentarios,
            @RequestParam EstadoRevision estado,
            HttpServletRequest request) {
        
        if (!roleExtractor.hasAnyRole(request, "ROLE_REVISOR", "ROLE_EDITOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol REVISOR, EDITOR o ADMIN");
        }
        
        return ResponseEntity.ok(publicacionService.actualizarRevision(revisionId, comentarios, estado));
    }
    
    @GetMapping("/publicacion/{publicacionId}")
    public ResponseEntity<?> findRevisionesByPublicacion(@PathVariable UUID publicacionId, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_AUTOR", "ROLE_REVISOR", "ROLE_EDITOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado");
        }
        
        return ResponseEntity.ok(publicacionService.findRevisionesByPublicacion(publicacionId));
    }
}