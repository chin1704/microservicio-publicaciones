package com.microservice.publicaciones.events;

import java.util.UUID;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ReviewRequested extends DomainEvent {
    private String titulo;
    private UUID revisorId;
    
    public ReviewRequested(String aggregateId, String titulo, UUID revisorId) {
        super();
        setAggregateId(aggregateId);
        setEventType("ReviewRequested");
        this.titulo = titulo;
        this.revisorId = revisorId;
    }
}