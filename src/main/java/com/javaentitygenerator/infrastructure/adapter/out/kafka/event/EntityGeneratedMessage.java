package com.javaentitygenerator.infrastructure.adapter.out.kafka.event;

/** Format JSON publié sur le topic. Le code généré n'est volontairement pas diffusé. */
public record EntityGeneratedMessage(
        String eventId,
        String eventType,
        String aggregateName,
        String idType,
        String timestamp
) {
}
