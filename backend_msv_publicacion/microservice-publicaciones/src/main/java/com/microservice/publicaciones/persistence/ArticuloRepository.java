package com.microservice.publicaciones.persistence;

import com.microservice.publicaciones.entities.Articulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ArticuloRepository extends JpaRepository<Articulo, UUID> {
    List<Articulo> findByRevistaObjetivo(String revistaObjetivo);
}