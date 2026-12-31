package com.javaentitygenerator.history.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Une génération enregistrée dans l'historique. */
public record GenerationRecord(
        UUID eventId,
        String entityName,
        String idType,
        Instant generatedAt,
        String status
) {

    public GenerationRecord {
        Objects.requireNonNull(eventId, "eventId");
        requireText(entityName, "entityName");
        requireText(idType, "idType");
        Objects.requireNonNull(generatedAt, "generatedAt");
        requireText(status, "status");
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
    }
}
