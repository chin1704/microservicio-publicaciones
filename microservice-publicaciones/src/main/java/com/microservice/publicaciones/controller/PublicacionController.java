package com.microservice.publicaciones.controller;

import com.microservice.publicaciones.entities.Articulo;
import com.microservice.publicaciones.entities.Libro;
import com.microservice.publicaciones.entities.Publicacion;
import com.microservice.publicaciones.enums.EstadoPublicacion;
import com.microservice.publicaciones.service.IPublicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionController {
    
    @Autowired
    private IPublicacionService publicacionService;
    
    @PostMapping("/articulos")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> crearArticulo(@RequestBody Articulo articulo) {
        return ResponseEntity.ok(publicacionService.saveArticulo(articulo));
    }
    
    @PostMapping("/libros")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> crearLibro(@RequestBody Libro libro) {
        return ResponseEntity.ok(publicacionService.saveLibro(libro));
    }
    
    @GetMapping("/all")
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(publicacionService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(publicacionService.findById(id));
    }
    
    @GetMapping("/autor/{autorId}")
    public ResponseEntity<?> findByAutor(@PathVariable Long autorId) {
        return ResponseEntity.ok(publicacionService.findByAutor(autorId));
    }
    
    @GetMapping("/estado/{estado}")
    public ResponseEntity<?> findByEstado(@PathVariable EstadoPublicacion estado) {
        return ResponseEntity.ok(publicacionService.findByEstado(estado));
    }
    
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable UUID id, @RequestParam EstadoPublicacion nuevoEstado) {
        return ResponseEntity.ok(publicacionService.cambiarEstado(id, nuevoEstado));
    }
    
    @PutMapping("/{id}/incrementar-version")
    public ResponseEntity<?> incrementarVersion(@PathVariable UUID id) {
        return ResponseEntity.ok(publicacionService.incrementarVersion(id));
    }
    
    @GetMapping("/articulos/revista/{revista}")
    public ResponseEntity<?> findArticulosByRevista(@PathVariable String revista) {
        return ResponseEntity.ok(publicacionService.findArticulosByRevista(revista));
    }
    
    @GetMapping("/libros/isbn/{isbn}")
    public ResponseEntity<?> findLibrosByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(publicacionService.findLibrosByIsbn(isbn));
    }
}
