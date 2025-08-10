package com.microservice.publicaciones.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.microservice.publicaciones.enums.TipoPublicacion;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@DiscriminatorValue("LIBRO")
@Getter
@Setter
@AllArgsConstructor 
public class Libro extends Publicacion {
    
    private String isbn;
    
    @Column(name = "numero_paginas")
    private Integer numeroPaginas;
    
    private String edicion;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "capitulos", columnDefinition = "jsonb")
    private List<Map<String, Object>> capitulos;
    
    public Libro() {
        setTipo(TipoPublicacion.LIBRO);
    }
    
    public Libro(String titulo, String resumen, UUID autorPrincipalId) {
        setTitulo(titulo);
        setResumen(resumen);
        setAutorPrincipalId(autorPrincipalId);
        setTipo(TipoPublicacion.LIBRO);
    }
}