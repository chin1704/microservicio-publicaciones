package com.microservice.publicaciones.events;

import java.util.UUID;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PublicationApproved extends DomainEvent {
    private String titulo;
    private UUID autorId;
    
    public PublicationApproved(String aggregateId, String titulo, UUID autorId) {
        super();
        setAggregateId(aggregateId);
        setEventType("PublicationApproved");
        this.titulo = titulo;
        this.autorId = autorId;
    }
}