package com.javaentitygenerator.history.infrastructure.adapter.in.kafka;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EntityGeneratedMessageTest {

    private final String id = UUID.randomUUID().toString();

    @Test
    void shouldConvertValidMessage() {
        var record = message(id, "ENTITY_GENERATED", 1, "Commande", "2026-12-30T10:00:00Z")
                .toRecord();

        assertEquals("Commande", record.entityName());
        assertEquals(id, record.eventId().toString());
    }

    @Test
    void shouldRejectInvalidMessages() {
        for (EntityGeneratedMessage invalid : new EntityGeneratedMessage[] {
                message(null, "ENTITY_GENERATED", 1, "Commande", "2026-12-30T10:00:00Z"),
                message("abc", "ENTITY_GENERATED", 1, "Commande", "2026-12-30T10:00:00Z"),
                message(id, "OTHER", 1, "Commande", "2026-12-30T10:00:00Z"),
                message(id, "ENTITY_GENERATED", null, "Commande", "2026-12-30T10:00:00Z"),
                message(id, "ENTITY_GENERATED", 1, " ", "2026-12-30T10:00:00Z"),
                message(id, "ENTITY_GENERATED", 1, "Commande", "hier")}) {

            assertThrows(InvalidEventException.class, invalid::toRecord);
        }
    }

    private static EntityGeneratedMessage message(
            String eventId, String type, Integer version, String name, String timestamp) {

        return new EntityGeneratedMessage(
                eventId, type, version, name, "UUID", "SUCCESS", timestamp);
    }
}
