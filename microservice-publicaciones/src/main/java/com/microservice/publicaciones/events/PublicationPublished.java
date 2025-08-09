package com.microservice.publicaciones.events;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PublicationPublished extends DomainEvent {
    private String titulo;
    private Long autorId;
    private String tipo;
    
    public PublicationPublished(String aggregateId, String titulo, Long autorId, String tipo) {
        super();
        setAggregateId(aggregateId);
        setEventType("PublicationPublished");
        this.titulo = titulo;
        this.autorId = autorId;
        this.tipo = tipo;
    }
}