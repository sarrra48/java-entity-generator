package com.javaentitygenerator.domain.event;

import java.time.Instant;
import java.util.Objects;

public record EntityGeneratedEvent(
        String aggregateName,
        String generatedCode,
        Instant occurredAt) {

    public EntityGeneratedEvent {
        Objects.requireNonNull(aggregateName);
        Objects.requireNonNull(generatedCode);
        Objects.requireNonNull(occurredAt);
    }
}
