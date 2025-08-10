package com.microservice.publicaciones.events;

import java.util.UUID;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PublicationReadyForCatalog extends DomainEvent {
    private String titulo;
    private String resumen;
    private UUID autorId;
    private String tipo;
    
    public PublicationReadyForCatalog(String aggregateId, String titulo, String resumen, UUID autorId, String tipo) {
        super();
        setAggregateId(aggregateId);
        setEventType("PublicationReadyForCatalog");
        this.titulo = titulo;
        this.resumen = resumen;
        this.autorId = autorId;
        this.tipo = tipo;
    }
}