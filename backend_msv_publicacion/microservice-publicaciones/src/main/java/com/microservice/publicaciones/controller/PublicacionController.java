package com.microservice.publicaciones.controller;

import com.microservice.publicaciones.entities.Articulo;
import com.microservice.publicaciones.entities.Libro;
import com.microservice.publicaciones.entities.Publicacion;
import com.microservice.publicaciones.enums.EstadoPublicacion;
import com.microservice.publicaciones.security.HeaderRoleExtractor;
import com.microservice.publicaciones.service.IPublicacionService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionController {
    
    @Autowired
    private IPublicacionService publicacionService;
    
    @Autowired
    private HeaderRoleExtractor roleExtractor;
    
    @PostMapping("/articulos")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> crearArticulo(@RequestBody Articulo articulo, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_AUTOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol AUTOR o ADMIN");
        }
        
        return ResponseEntity.ok(publicacionService.saveArticulo(articulo));
    }
    
    @PostMapping("/libros")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> crearLibro(@RequestBody Libro libro, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_AUTOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol AUTOR o ADMIN");
        }
        
        return ResponseEntity.ok(publicacionService.saveLibro(libro));
    }
    
    @GetMapping("/all")
    public ResponseEntity<?> findAll(HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_EDITOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol EDITOR o ADMIN");
        }
        
        return ResponseEntity.ok(publicacionService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_AUTOR", "ROLE_REVISOR", "ROLE_EDITOR", "ROLE_ADMIN", "ROLE_LECTOR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado");
        }
        
        return ResponseEntity.ok(publicacionService.findById(id));
    }
    
    @GetMapping("/autor/{autorId}")
    public ResponseEntity<?> findByAutor(@PathVariable UUID autorId, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_AUTOR", "ROLE_EDITOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol AUTOR, EDITOR o ADMIN");
        }
        
        // Si es AUTOR, solo puede ver sus propias publicaciones
        if (roleExtractor.hasRole(request, "ROLE_AUTOR") && 
            !roleExtractor.hasAnyRole(request, "ROLE_EDITOR", "ROLE_ADMIN")) {
            UUID currentUserId = roleExtractor.getCurrentUserId(request);
            if (!autorId.equals(currentUserId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Solo puedes ver tus propias publicaciones");
            }
        }

        System.out.println("aaa: "+autorId);
        
        return ResponseEntity.ok(publicacionService.findByAutor(autorId));
    }
    
    @GetMapping("/estado/{estado}")
    public ResponseEntity<?> findByEstado(@PathVariable EstadoPublicacion estado, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_REVISOR", "ROLE_EDITOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol REVISOR, EDITOR o ADMIN");
        }
        
        return ResponseEntity.ok(publicacionService.findByEstado(estado));
    }
    
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable UUID id, @RequestParam EstadoPublicacion nuevoEstado, HttpServletRequest request) {
        
        if (!roleExtractor.hasAnyRole(request, "ROLE_REVISOR", "ROLE_EDITOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol REVISOR, EDITOR o ADMIN");
        }
        
        
        // ROLE_REVISOR: Solo puede cambiar a estados de evaluación
        if (roleExtractor.hasRole(request, "ROLE_REVISOR") && 
            !roleExtractor.hasAnyRole(request, "ROLE_EDITOR", "ROLE_ADMIN")) {
            
            List<EstadoPublicacion> estadosPermitidosRevisor = Arrays.asList(
                EstadoPublicacion.EN_REVISION,
                EstadoPublicacion.CAMBIOS_SOLICITADOS
            );
            
            if (!estadosPermitidosRevisor.contains(nuevoEstado)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Como REVISOR, solo puedes cambiar a: EN_REVISION o CAMBIOS_SOLICITADOS");
            }
        }
        
        // ROLE_EDITOR: Puede aprobar, rechazar, enviar a revisión y publicar
        else if (roleExtractor.hasRole(request, "ROLE_EDITOR") && 
                !roleExtractor.hasRole(request, "ROLE_ADMIN")) {
            
            List<EstadoPublicacion> estadosPermitidosEditor = Arrays.asList(
                EstadoPublicacion.EN_REVISION,
                EstadoPublicacion.CAMBIOS_SOLICITADOS,
                EstadoPublicacion.APROBADO,
                EstadoPublicacion.PUBLICADO,
                EstadoPublicacion.RETIRADO
            );
            
            if (!estadosPermitidosEditor.contains(nuevoEstado)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Como EDITOR, no puedes cambiar a ese estado");
            }
        }
        
        // ROLE_ADMIN: Puede cambiar a cualquier estado (sin restricciones)
        try {
            // Obtener el estado actual de la publicación
            Publicacion publicacion = publicacionService.findById(id);
            EstadoPublicacion estadoActual = publicacion.getEstado();
            
            // Validar transiciones de estado válidas
            if (!esTransicionValida(estadoActual, nuevoEstado)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(String.format("No se puede cambiar de %s a %s", estadoActual, nuevoEstado));
            }
            
            // Ejecutar el cambio de estado
            return ResponseEntity.ok(publicacionService.cambiarEstado(id, nuevoEstado));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Publicación no encontrada");
        }
    }

    private boolean esTransicionValida(EstadoPublicacion estadoActual, EstadoPublicacion nuevoEstado) {
        switch (estadoActual) {
            case BORRADOR:
                return nuevoEstado == EstadoPublicacion.EN_REVISION;
                
            case EN_REVISION:
                return Arrays.asList(
                    EstadoPublicacion.CAMBIOS_SOLICITADOS,
                    EstadoPublicacion.APROBADO
                ).contains(nuevoEstado);
                
            case CAMBIOS_SOLICITADOS:
                return nuevoEstado == EstadoPublicacion.EN_REVISION;
                
            case APROBADO:
                return Arrays.asList(
                    EstadoPublicacion.PUBLICADO,
                    EstadoPublicacion.RETIRADO
                ).contains(nuevoEstado);
                
            case PUBLICADO:
                return nuevoEstado == EstadoPublicacion.RETIRADO;
                
            case RETIRADO:
                return nuevoEstado == EstadoPublicacion.EN_REVISION;
                
            default:
                return false;
        }
    }
    
    @PutMapping("/{id}/incrementar-version")
    public ResponseEntity<?> incrementarVersion(@PathVariable UUID id, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_AUTOR", "ROLE_ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado: Se requiere rol AUTOR o ADMIN");
        }
        
        return ResponseEntity.ok(publicacionService.incrementarVersion(id));
    }
    
    @GetMapping("/articulos/revista/{revista}")
    public ResponseEntity<?> findArticulosByRevista(@PathVariable String revista, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_AUTOR", "ROLE_REVISOR", "ROLE_EDITOR", "ROLE_ADMIN", "ROLE_LECTOR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado");
        }
        
        return ResponseEntity.ok(publicacionService.findArticulosByRevista(revista));
    }
    
    @GetMapping("/libros/isbn/{isbn}")
    public ResponseEntity<?> findLibrosByIsbn(@PathVariable String isbn, HttpServletRequest request) {
        if (!roleExtractor.hasAnyRole(request, "ROLE_AUTOR", "ROLE_REVISOR", "ROLE_EDITOR", "ROLE_ADMIN", "ROLE_LECTOR")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acceso denegado");
        }
        
        return ResponseEntity.ok(publicacionService.findLibrosByIsbn(isbn));
    }
}