package com.microservice.auth.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.access.prepost.PreAuthorize;

import com.microservice.auth.entity.Autor;
import com.microservice.auth.service.IAutorService;
import com.microservice.auth.service.JwtService;
import com.microservice.auth.dto.RegisterRequest;
import com.microservice.auth.dto.LoginRequest;
import com.microservice.auth.dto.RefreshTokenRequest;
import com.microservice.auth.dto.AuthResponse;
import com.microservice.auth.dto.AutorResponse;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private IAutorService autorService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            Autor autor = autorService.registerAutor(request);
            return ResponseEntity.status(201).body(Map.of(
                "message", "Autor registrado exitosamente",
                "autorId", autor.getId()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticate(@RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getEmail(),
                    request.getPassword()
                )
            );

            UserDetails userDetails = autorService.loadUserByUsername(request.getEmail());
            String accessToken = jwtService.generateToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            Autor autor = autorService.findByEmail(request.getEmail());

            AuthResponse response = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(86400L)
                .autorInfo(AutorResponse.from(autor))
                .build();

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            String refreshToken = request.getRefreshToken();
            String userEmail = jwtService.extractUsername(refreshToken);
            
            if (userEmail != null) {
                UserDetails userDetails = autorService.loadUserByUsername(userEmail);
                
                if (jwtService.isTokenValid(refreshToken, userDetails)) {
                    String newAccessToken = jwtService.generateToken(userDetails);
                    
                    return ResponseEntity.ok(Map.of(
                        "accessToken", newAccessToken,
                        "tokenType", "Bearer",
                        "expiresIn", 86400
                    ));
                }
            }
            return ResponseEntity.status(401).body(Map.of("error", "Token de refresh inválido"));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Token de refresh inválido"));
        }
    }

    @PostMapping("/introspect")
    public ResponseEntity<?> introspectToken(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        
        if (token == null || !jwtService.validateToken(token)) {
            return ResponseEntity.ok(Map.of("active", false));
        }

        try {
            String username = jwtService.extractUsername(token);
            List<String> roles = jwtService.extractRoles(token);
            
            return ResponseEntity.ok(Map.of(
                "active", true,
                "username", username,
                "roles", roles
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("active", false));
        }
    }

    @GetMapping("/jwks")
    public ResponseEntity<?> getJwks() {
        return ResponseEntity.ok(Map.of(
            "keys", List.of(Map.of(
                "kty", "oct",
                "use", "sig",
                "alg", "HS256"
            ))
        ));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('AUTOR') or hasRole('REVISOR') or hasRole('EDITOR') or hasRole('ADMIN')")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            Autor autor = autorService.findByEmail(authentication.getName());
            return ResponseEntity.ok(AutorResponse.from(autor));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Usuario no encontrado"));
        }
    }
}