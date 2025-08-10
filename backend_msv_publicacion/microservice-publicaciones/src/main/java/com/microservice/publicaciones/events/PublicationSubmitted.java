package com.microservice.publicaciones.events;

import java.util.UUID;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PublicationSubmitted extends DomainEvent {
    private String titulo;
    private UUID autorId;
    private String tipo;
    
    public PublicationSubmitted(String aggregateId, String titulo, UUID autorId, String tipo) {
        super();
        setAggregateId(aggregateId);
        setEventType("PublicationSubmitted");
        this.titulo = titulo;
        this.autorId = autorId;
        this.tipo = tipo;
    }
}