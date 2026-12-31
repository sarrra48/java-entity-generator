package com.javaentitygenerator.domain.event;

import com.javaentitygenerator.domain.model.FieldType;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record EntityGeneratedEvent(
        UUID eventId,
        String entityName,
        FieldType idType,
        String generatedCode,
        Instant occurredAt) {

    public EntityGeneratedEvent {
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(entityName);
        Objects.requireNonNull(idType);
        Objects.requireNonNull(generatedCode);
        Objects.requireNonNull(occurredAt);
    }
}
