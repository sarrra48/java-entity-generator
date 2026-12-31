package com.javaentitygenerator.history.infrastructure.adapter.in.kafka;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.javaentitygenerator.history.domain.model.GenerationRecord;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * Copie, propre à ce service, du contrat contracts/entity-generated.schema.json.
 * Les champs ajoutés ultérieurement sont ignorés.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntityGeneratedMessage(
        String eventId,
        String eventType,
        Integer schemaVersion,
        String entityName,
        String idType,
        String status,
        String timestamp
) {

    public GenerationRecord toRecord() {
        if (!"ENTITY_GENERATED".equals(eventType)) {
            throw new InvalidEventException("Type d'événement inconnu : " + eventType);
        }
        if (schemaVersion == null || schemaVersion != 1) {
            throw new InvalidEventException("Version de schéma non prise en charge : " + schemaVersion);
        }
        try {
            return new GenerationRecord(
                    UUID.fromString(required(eventId, "eventId")),
                    entityName,
                    idType,
                    Instant.parse(required(timestamp, "timestamp")),
                    status);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new InvalidEventException("Événement invalide : " + e.getMessage(), e);
        }
    }

    private static String required(String value, String name) {
        if (value == null) {
            throw new InvalidEventException("Champ manquant : " + name);
        }
        return value;
    }
}
