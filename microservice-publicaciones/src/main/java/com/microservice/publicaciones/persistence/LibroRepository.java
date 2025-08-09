package com.microservice.publicaciones.persistence;

import com.microservice.publicaciones.entities.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LibroRepository extends JpaRepository<Libro, UUID> {
    List<Libro> findByIsbn(String isbn);
}