package com.microservice.publicaciones.service;

import com.microservice.publicaciones.entities.*;
import com.microservice.publicaciones.enums.EstadoPublicacion;
import com.microservice.publicaciones.enums.EstadoRevision;
import com.microservice.publicaciones.events.*;
import com.microservice.publicaciones.persistence.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PublicacionServiceImpl implements IPublicacionService {
    
    @Autowired
    private PublicacionRepository publicacionRepository;
    
    @Autowired
    private ArticuloRepository articuloRepository;
    
    @Autowired
    private LibroRepository libroRepository;
    
    @Autowired
    private RevisionRepository revisionRepository;
    
    @Autowired
    private OutboxEventRepository outboxEventRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public List<Publicacion> findAll() {
        return publicacionRepository.findAll();
    }
    
    @Override
    public Publicacion findById(UUID id) {
        return publicacionRepository.findById(id).orElseThrow(
            () -> new RuntimeException("Publicación no encontrada con id: " + id)
        );
    }
    
    @Override
    public Publicacion save(Publicacion publicacion) {
        Publicacion savedPublication = publicacionRepository.save(publicacion);
        
        // Generar evento de dominio
        PublicationSubmitted event = new PublicationSubmitted(
            savedPublication.getId().toString(),
            savedPublication.getTitulo(),
            savedPublication.getAutorPrincipalId(),
            savedPublication.getTipo().toString()
        );
        
        saveOutboxEvent(event);
        return savedPublication;
    }
    
    @Override
    public List<Publicacion> findByAutor(Long autorId) {
        return publicacionRepository.findByAutorPrincipalIdOrCoAutor(autorId);
    }
    
    @Override
    public List<Publicacion> findByEstado(EstadoPublicacion estado) {
        return publicacionRepository.findByEstado(estado);
    }
    
    @Override
    public Articulo saveArticulo(Articulo articulo) {
        return (Articulo) save(articulo);
    }
    
    @Override
    public List<Articulo> findArticulosByRevista(String revista) {
        return articuloRepository.findByRevistaObjetivo(revista);
    }
    
    @Override
    public Libro saveLibro(Libro libro) {
        return (Libro) save(libro);
    }
    
    @Override
    public List<Libro> findLibrosByIsbn(String isbn) {
        return libroRepository.findByIsbn(isbn);
    }
    
    @Override
    public Publicacion cambiarEstado(UUID id, EstadoPublicacion nuevoEstado) {
        Publicacion publicacion = findById(id);
        EstadoPublicacion estadoAnterior = publicacion.getEstado();
        publicacion.setEstado(nuevoEstado);
        
        Publicacion updatedPublication = publicacionRepository.save(publicacion);
        
        // Generar eventos según el cambio de estado
        generateStateChangeEvents(updatedPublication, estadoAnterior, nuevoEstado);
        
        return updatedPublication;
    }
    
    @Override
    public Publicacion incrementarVersion(UUID id) {
        Publicacion publicacion = findById(id);
        publicacion.setVersionActual(publicacion.getVersionActual() + 1);
        return publicacionRepository.save(publicacion);
    }
    
    @Override
    public Revision crearRevision(UUID publicacionId, Long revisorId) {
        Publicacion publicacion = findById(publicacionId);
        
        Revision revision = Revision.builder()
            .publicacionId(publicacionId)
            .revisorId(revisorId)
            .estadoRevision(EstadoRevision.PENDIENTE)
            .build();
            
        Revision savedRevision = revisionRepository.save(revision);
        
        // Generar evento de revisión solicitada
        ReviewRequested event = new ReviewRequested(
            publicacionId.toString(),
            publicacion.getTitulo(),
            revisorId
        );
        
        saveOutboxEvent(event);
        return savedRevision;
    }
    
    @Override
    public Revision actualizarRevision(UUID revisionId, String comentarios, EstadoRevision estado) {
        Revision revision = revisionRepository.findById(revisionId).orElseThrow();
        revision.setComentarios(comentarios);
        revision.setEstadoRevision(estado);
        
        if (estado == EstadoRevision.ACEPTADA || estado == EstadoRevision.RECHAZADA) {
            revision.setFechaCompletada(LocalDateTime.now());
        }
        
        return revisionRepository.save(revision);
    }
    
    @Override
    public List<Revision> findRevisionesByPublicacion(UUID publicacionId) {
        return revisionRepository.findByPublicacionId(publicacionId);
    }
    
    private void generateStateChangeEvents(Publicacion publicacion, EstadoPublicacion estadoAnterior, EstadoPublicacion nuevoEstado) {
        try {
            switch (nuevoEstado) {
                case APROBADO:
                    PublicationApproved approvedEvent = new PublicationApproved(
                        publicacion.getId().toString(),
                        publicacion.getTitulo(),
                        publicacion.getAutorPrincipalId()
                    );
                    saveOutboxEvent(approvedEvent);
                    break;
                    
                case PUBLICADO:
                    PublicationPublished publishedEvent = new PublicationPublished(
                        publicacion.getId().toString(),
                        publicacion.getTitulo(),
                        publicacion.getAutorPrincipalId(),
                        publicacion.getTipo().toString()
                    );
                    saveOutboxEvent(publishedEvent);
                    
                    // Evento especial para el catálogo
                    PublicationReadyForCatalog catalogEvent = new PublicationReadyForCatalog(
                        publicacion.getId().toString(),
                        publicacion.getTitulo(),
                        publicacion.getResumen(),
                        publicacion.getAutorPrincipalId(),
                        publicacion.getTipo().toString()
                    );
                    saveOutboxEvent(catalogEvent);
                    break;
            }
        } catch (Exception e) {
            throw new RuntimeException("Error generando eventos de cambio de estado", e);
        }
    }
    
    private void saveOutboxEvent(DomainEvent event) {
        try {
            String eventData = objectMapper.writeValueAsString(event);
            
            OutboxEvent outboxEvent = OutboxEvent.builder()
                .aggregateId(event.getAggregateId())
                .eventType(event.getEventType())
                .eventData(eventData)
                .processed(false)
                .build();
                
            outboxEventRepository.save(outboxEvent);
        } catch (Exception e) {
            throw new RuntimeException("Error guardando evento en outbox", e);
        }
    }
}