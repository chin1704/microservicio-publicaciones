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
@DiscriminatorValue("ARTICULO")
@Getter
@Setter
@AllArgsConstructor
public class Articulo extends Publicacion {
    
    @Column(name = "revista_objetivo")
    private String revistaObjetivo;
    
    private String seccion;
    
    @ElementCollection
    @CollectionTable(name = "articulo_referencias", joinColumns = @JoinColumn(name = "articulo_id"))
    @Column(name = "referencia", length = 1000)
    private List<String> referenciasBibliograficas;
    
    @Column(name = "numero_figuras")
    private Integer figuras = 0;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tabla_figuras_metadata", columnDefinition = "jsonb")
    private Map<String, Object> tablaFigurasMetadata;
    
    public Articulo() {
        setTipo(TipoPublicacion.ARTICULO);
    }
    
    public Articulo(String titulo, String resumen, UUID autorPrincipalId) {
        setTitulo(titulo);
        setResumen(resumen);
        setAutorPrincipalId(autorPrincipalId);
        setTipo(TipoPublicacion.ARTICULO);
    }
}