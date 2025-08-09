package com.microservice.publicaciones.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;

@Entity
@DiscriminatorValue("LIBRO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Libro extends Publicacion {
    
    private String isbn;
    
    @Column(name = "numero_paginas")
    private Integer numeroPaginas;
    
    private String edicion;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "capitulos", columnDefinition = "jsonb")
    private List<Map<String, Object>> capitulos;
    
    public Libro(String titulo, String resumen, Long autorPrincipalId) {
        setTitulo(titulo);
        setResumen(resumen);
        setAutorPrincipalId(autorPrincipalId);
        setTipo(com.microservice.publicaciones.enums.TipoPublicacion.LIBRO);
    }
}