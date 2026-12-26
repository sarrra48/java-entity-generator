package com.javaentitygenerator.infrastructure.adapter.out.kafka;

import com.javaentitygenerator.application.port.out.EntityGeneratedEventPublisher;
import com.javaentitygenerator.domain.event.EntityGeneratedEvent;
import com.javaentitygenerator.infrastructure.adapter.out.kafka.event.EntityGeneratedMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

/** Prend le pas (@Primary) sur le publisher de logs tant que Kafka est activé. */
@Component
@Primary
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class EntityGeneratedKafkaPublisher implements EntityGeneratedEventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(EntityGeneratedKafkaPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final String topic;

    public EntityGeneratedKafkaPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper,
            @Value("${app.kafka.topic}") String topic) {

        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.topic = topic;
    }

    @Override
    public void publish(EntityGeneratedEvent event) {
        EntityGeneratedMessage message = new EntityGeneratedMessage(
                UUID.randomUUID().toString(),
                "ENTITY_GENERATED",
                event.aggregateName(),
                event.idType().getJavaType(),
                event.occurredAt().toString());

        // Une panne Kafka ne doit pas faire échouer une génération réussie.
        try {
            kafkaTemplate
                    .send(topic, event.aggregateName(), jsonMapper.writeValueAsString(message))
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Événement non publié pour {}", event.aggregateName(), error);
                        }
                    });
        } catch (RuntimeException e) {
            log.error("Événement non publié pour {}", event.aggregateName(), e);
        }
    }
}
