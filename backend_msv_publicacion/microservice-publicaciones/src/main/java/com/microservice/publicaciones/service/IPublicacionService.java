package com.microservice.publicaciones.service;

import com.microservice.publicaciones.entities.Articulo;
import com.microservice.publicaciones.entities.Libro;
import com.microservice.publicaciones.entities.Publicacion;
import com.microservice.publicaciones.entities.Revision;
import com.microservice.publicaciones.enums.EstadoPublicacion;

import java.util.List;
import java.util.UUID;

public interface IPublicacionService {
    
    // Publicaciones
    List<Publicacion> findAll();
    Publicacion findById(UUID id);
    Publicacion save(Publicacion publicacion);
    List<Publicacion> findByAutor(UUID autorId);
    List<Publicacion> findByEstado(EstadoPublicacion estado);
    
    // Artículos
    Articulo saveArticulo(Articulo articulo);
    List<Articulo> findArticulosByRevista(String revista);
    
    // Libros
    Libro saveLibro(Libro libro);
    List<Libro> findLibrosByIsbn(String isbn);
    
    // Gestión de estados
    Publicacion cambiarEstado(UUID id, EstadoPublicacion nuevoEstado);
    Publicacion incrementarVersion(UUID id);
    
    // Revisiones
    Revision crearRevision(UUID publicacionId, UUID revisorId);
    Revision actualizarRevision(UUID revisionId, String comentarios, com.microservice.publicaciones.enums.EstadoRevision estado);
    List<Revision> findRevisionesByPublicacion(UUID publicacionId);
}
