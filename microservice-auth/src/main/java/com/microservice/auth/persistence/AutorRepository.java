package com.microservice.auth.persistence;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.microservice.auth.entity.Autor;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AutorRepository extends CrudRepository<Autor, UUID> {
    Optional<Autor> findByEmail(String email);
    boolean existsByEmail(String email);
}