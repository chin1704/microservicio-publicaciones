package com.microservice.publicaciones.persistence;

import com.microservice.publicaciones.entities.Publicacion;
import com.microservice.publicaciones.enums.EstadoPublicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PublicacionRepository extends JpaRepository<Publicacion, UUID> {
    
    List<Publicacion> findByAutorPrincipalId(UUID autorId);
    
    List<Publicacion> findByEstado(EstadoPublicacion estado);
    
    @Query("SELECT p FROM Publicacion p WHERE p.autorPrincipalId = ?1 OR ?1 MEMBER OF p.coAutoresIds")
    List<Publicacion> findByAutorPrincipalIdOrCoAutor(UUID autorId);
    
    @Query("SELECT p FROM Publicacion p WHERE LOWER(p.titulo) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Publicacion> findByTituloContaining(String titulo);
}