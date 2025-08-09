package com.microservice.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.microservice.auth.entity.Autor;
import com.microservice.auth.entity.Rol;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AutorResponse {
    
    private UUID id;
    private String nombres;
    private String apellidos;
    private String email;
    private String afiliacion;
    private String orcid;
    private String biografia;
    private String fotoUrl;
    private Set<String> roles;
    private Boolean activo;
    private LocalDateTime fechaCreacion;

    public static AutorResponse from(Autor autor) {
        return AutorResponse.builder()
                .id(autor.getId())
                .nombres(autor.getNombres())
                .apellidos(autor.getApellidos())
                .email(autor.getEmail())
                .afiliacion(autor.getAfiliacion())
                .orcid(autor.getOrcid())
                .biografia(autor.getBiografia())
                .fotoUrl(autor.getFotoUrl())
                .roles(autor.getRoles().stream()
                       .map(Rol::getNombre)
                       .collect(Collectors.toSet()))
                .activo(autor.getActivo())
                .fechaCreacion(autor.getFechaCreacion())
                .build();
    }
}