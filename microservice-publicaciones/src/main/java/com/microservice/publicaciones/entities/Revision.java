package com.microservice.publicaciones.entities;

import com.microservice.publicaciones.enums.EstadoRevision;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "revisiones")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Revision {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "publicacion_id", nullable = false)
    private UUID publicacionId;
    
    @Column(name = "revisor_id", nullable = false)
    private Long revisorId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_revision", nullable = false)
    private EstadoRevision estadoRevision = EstadoRevision.PENDIENTE;
    
    @Column(length = 2000)
    private String comentarios;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "historial_cambios", columnDefinition = "jsonb")
    private List<Map<String, Object>> historialCambios;
    
    @Column(name = "fecha_asignacion")
    private LocalDateTime fechaAsignacion;
    
    @Column(name = "fecha_completada")
    private LocalDateTime fechaCompletada;
    
    @PrePersist
    protected void onCreate() {
        fechaAsignacion = LocalDateTime.now();
    }
}