package com.microservice.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateAutorRequest {
    private String nombres;
    private String apellidos;
    private String afiliacion;
    private String orcid;
    private String biografia;
    private String fotoUrl;
}