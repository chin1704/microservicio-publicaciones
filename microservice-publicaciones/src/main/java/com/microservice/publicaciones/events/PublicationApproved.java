package com.microservice.publicaciones.events;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PublicationApproved extends DomainEvent {
    private String titulo;
    private Long autorId;
    
    public PublicationApproved(String aggregateId, String titulo, Long autorId) {
        super();
        setAggregateId(aggregateId);
        setEventType("PublicationApproved");
        this.titulo = titulo;
        this.autorId = autorId;
    }
}