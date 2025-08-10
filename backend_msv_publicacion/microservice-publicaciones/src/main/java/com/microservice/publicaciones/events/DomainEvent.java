package com.microservice.publicaciones.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class DomainEvent {
    private UUID eventId = UUID.randomUUID();
    private String aggregateId;
    private LocalDateTime occurredOn = LocalDateTime.now();
    private String eventType;
}