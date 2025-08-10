package com.microservice.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.microservice.auth.entity.Autor;
import com.microservice.auth.service.IAutorService;

import lombok.extern.slf4j.Slf4j;

import com.microservice.auth.dto.RegisterRequest;
import com.microservice.auth.dto.UpdateAutorRequest;
import com.microservice.auth.dto.AutorResponse;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/autor")
@Slf4j
public class AutorController {

    @Autowired
    private IAutorService autorService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> saveAutor(@RequestBody RegisterRequest request){
        try {
            Autor autor = autorService.registerAutor(request);
            return ResponseEntity.status(201).body(Map.of(
                "message", "Autor creado exitosamente",
                "autor", AutorResponse.from(autor)
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EDITOR', 'ROLE_REVISOR')")
    public ResponseEntity<List<AutorResponse>> findAllAutores(Authentication auth) {
        log.info("User accessing /autor/all: {}", auth.getName());
        log.info("User authorities: {}", auth.getAuthorities());
        
        List<AutorResponse> autores = autorService.findAll().stream()
                .map(AutorResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(autores);
}

    @GetMapping("/search/{id}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EDITOR', 'ROLE_REVISOR') or (#id == authentication.principal.id)")
    public ResponseEntity<?> findAutorById(@PathVariable UUID id) {
        try {
            Autor autor = autorService.findById(id);
            return ResponseEntity.ok(AutorResponse.from(autor));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or (#id == authentication.principal.id)")
    public ResponseEntity<?> updateAutor(@PathVariable UUID id, 
                                        @RequestBody UpdateAutorRequest request) {
        try {
            Autor autor = autorService.findById(id);
            
            // Actualizar campos permitidos
            if (request.getNombres() != null) {
                autor.setNombres(request.getNombres());
            }
            if (request.getApellidos() != null) {
                autor.setApellidos(request.getApellidos());
            }
            if (request.getAfiliacion() != null) {
                autor.setAfiliacion(request.getAfiliacion());
            }
            if (request.getOrcid() != null) {
                autor.setOrcid(request.getOrcid());
            }
            if (request.getBiografia() != null) {
                autor.setBiografia(request.getBiografia());
            }
            if (request.getFotoUrl() != null) {
                autor.setFotoUrl(request.getFotoUrl());
            }
            
            autorService.save(autor);
            
            return ResponseEntity.ok(Map.of(
                "message", "Autor actualizado exitosamente",
                "autor", AutorResponse.from(autor)
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> deleteAutor(@PathVariable UUID id) {
        try {
            autorService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Autor eliminado exitosamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/toggle-status/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> toggleAutorStatus(@PathVariable UUID id) {
        try {
            Autor autor = autorService.findById(id);
            autor.setActivo(!autor.getActivo());
            autorService.save(autor);
            
            return ResponseEntity.ok(Map.of(
                "message", "Estado del autor actualizado",
                "autor", AutorResponse.from(autor)
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

