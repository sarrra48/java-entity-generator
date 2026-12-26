package com.javaentitygenerator.domain.event;

import com.javaentitygenerator.domain.model.FieldType;

import java.time.Instant;
import java.util.Objects;

public record EntityGeneratedEvent(
        String aggregateName,
        FieldType idType,
        String generatedCode,
        Instant occurredAt) {

    public EntityGeneratedEvent {
        Objects.requireNonNull(aggregateName);
        Objects.requireNonNull(idType);
        Objects.requireNonNull(generatedCode);
        Objects.requireNonNull(occurredAt);
    }
}
