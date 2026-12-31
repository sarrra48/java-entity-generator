<<<<<<< HEAD:src/main/java/com/javaentitygenerator/domain/event/EntityGeneratedEvent.java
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
=======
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
>>>>>>> feature/domain-core:generator-service/src/main/java/com/javaentitygenerator/domain/event/EntityGeneratedEvent.java
