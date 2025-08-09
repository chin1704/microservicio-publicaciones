package com.microservice.publicaciones.persistence;

import com.microservice.publicaciones.entities.Revision;
import com.microservice.publicaciones.enums.EstadoRevision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RevisionRepository extends JpaRepository<Revision, UUID> {
    
    List<Revision> findByPublicacionId(UUID publicacionId);
    
    List<Revision> findByRevisorId(Long revisorId);
    
    List<Revision> findByEstadoRevision(EstadoRevision estado);
}