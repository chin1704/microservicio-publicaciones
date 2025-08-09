package com.microservice.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "autores")
public class Autor {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String nombres;

    @Column(nullable = false) 
    private String apellidos;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password; // Para autenticación

    private String afiliacion;

    private String orcid;

    @Column(columnDefinition = "TEXT")
    private String biografia;

    private String fotoUrl;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "autor_roles",
        joinColumns = @JoinColumn(name = "autor_id"),
        inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    
    @Builder.Default
    private Set<Rol> roles = new HashSet<>();

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @CreationTimestamp
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;
}