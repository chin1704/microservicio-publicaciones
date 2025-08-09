package com.microservice.publicaciones.controller;

import com.microservice.publicaciones.entities.Revision;
import com.microservice.publicaciones.enums.EstadoRevision;
import com.microservice.publicaciones.service.IPublicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/revisiones")
public class RevisionController {
    
    @Autowired
    private IPublicacionService publicacionService;
    
    @PostMapping("/crear")
    public ResponseEntity<?> crearRevision(@RequestParam UUID publicacionId, @RequestParam Long revisorId) {
        return ResponseEntity.ok(publicacionService.crearRevision(publicacionId, revisorId));
    }
    
    @PutMapping("/{revisionId}")
    public ResponseEntity<?> actualizarRevision(
            @PathVariable UUID revisionId,
            @RequestParam String comentarios,
            @RequestParam EstadoRevision estado) {
        return ResponseEntity.ok(publicacionService.actualizarRevision(revisionId, comentarios, estado));
    }
    
    @GetMapping("/publicacion/{publicacionId}")
    public ResponseEntity<?> findRevisionesByPublicacion(@PathVariable UUID publicacionId) {
        return ResponseEntity.ok(publicacionService.findRevisionesByPublicacion(publicacionId));
    }
}