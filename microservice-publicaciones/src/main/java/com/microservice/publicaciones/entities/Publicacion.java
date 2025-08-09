package com.microservice.publicaciones.entities;

import com.microservice.publicaciones.enums.EstadoPublicacion;
import com.microservice.publicaciones.enums.TipoPublicacion;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "publicaciones")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class Publicacion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(nullable = false)
    private String titulo;
    
    @Column(length = 2000)
    private String resumen;
    
    @ElementCollection
    @CollectionTable(name = "publicacion_palabras_clave", joinColumns = @JoinColumn(name = "publicacion_id"))
    @Column(name = "palabra_clave")
    private List<String> palabrasClave;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPublicacion estado = EstadoPublicacion.BORRADOR;
    
    @Column(name = "version_actual")
    private Integer versionActual = 1;
    
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
    
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;
    
    @Column(name = "autor_principal_id", nullable = false)
    private Long autorPrincipalId;
    
    @ElementCollection
    @CollectionTable(name = "publicacion_coautores", joinColumns = @JoinColumn(name = "publicacion_id"))
    @Column(name = "coautor_id")
    private List<Long> coAutoresIds;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", insertable = false, updatable = false)
    private TipoPublicacion tipo;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadatos", columnDefinition = "jsonb")
    private Map<String, Object> metadatos;
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }
}