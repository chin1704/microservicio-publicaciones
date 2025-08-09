package com.microservice.publicaciones.events;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ReviewRequested extends DomainEvent {
    private String titulo;
    private Long revisorId;
    
    public ReviewRequested(String aggregateId, String titulo, Long revisorId) {
        super();
        setAggregateId(aggregateId);
        setEventType("ReviewRequested");
        this.titulo = titulo;
        this.revisorId = revisorId;
    }
}