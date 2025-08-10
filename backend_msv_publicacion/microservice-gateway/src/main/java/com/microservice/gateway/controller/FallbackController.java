package com.microservice.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/auth")
    public ResponseEntity<?> authFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "error", "Service Unavailable",
            "message", "El servicio de autenticación no está disponible temporalmente",
            "timestamp", Instant.now().toString()
        ));
    }

    @PostMapping("/auth")
    public ResponseEntity<?> authPostFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "error", "Service Unavailable", 
            "message", "El servicio de autenticación no está disponible temporalmente",
            "timestamp", Instant.now().toString()
        ));
    }

    @GetMapping("/autor")
    public ResponseEntity<?> autorFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "error", "Service Unavailable",
            "message", "El servicio de autores no está disponible temporalmente", 
            "timestamp", Instant.now().toString()
        ));
    }

    @PostMapping("/autor")
    public ResponseEntity<?> autorPostFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "error", "Service Unavailable",
            "message", "El servicio de autores no está disponible temporalmente",
            "timestamp", Instant.now().toString()
        ));
    }

    @PutMapping("/autor")
    public ResponseEntity<?> autorPutFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "error", "Service Unavailable",
            "message", "El servicio de autores no está disponible temporalmente",
            "timestamp", Instant.now().toString()
        ));
    }

    @DeleteMapping("/autor")
    public ResponseEntity<?> autorDeleteFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "error", "Service Unavailable",
            "message", "El servicio de autores no está disponible temporalmente",
            "timestamp", Instant.now().toString()
        ));
    }
}