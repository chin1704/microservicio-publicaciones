package com.microservice.auth.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.userdetails.UserDetailsService;

import com.microservice.auth.dto.RegisterRequest;
import com.microservice.auth.entity.Autor;

public interface IAutorService extends UserDetailsService {
    
    List<Autor> findAll();
    Autor findById(UUID id);
    Autor findByEmail(String email);
    void save(Autor autor);
    void delete(UUID id);
    Autor registerAutor(RegisterRequest request);
    
    Autor findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

}