package com.javaentitygenerator.infrastructure.adapter.out.kafka.event;

import com.javaentitygenerator.domain.event.EntityGeneratedEvent;

/**
 * Contrat JSON publié sur le topic (voir contracts/entity-generated.schema.json).
 * Le code généré n'est volontairement pas diffusé.
 */
public record EntityGeneratedMessage(
        String eventId,
        String eventType,
        int schemaVersion,
        String entityName,
        String idType,
        String status,
        String timestamp
) {

    public static EntityGeneratedMessage from(EntityGeneratedEvent event) {
        return new EntityGeneratedMessage(
                event.eventId().toString(),
                "ENTITY_GENERATED",
                1,
                event.entityName(),
                event.idType().getJavaType(),
                "SUCCESS",
                event.occurredAt().toString());
    }
}
