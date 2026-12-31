package com.javaentitygenerator.history.infrastructure.adapter.in.kafka;

import com.javaentitygenerator.history.application.port.in.RecordGenerationUseCase;
import com.javaentitygenerator.history.domain.model.GenerationRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class EntityGeneratedEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(EntityGeneratedEventConsumer.class);

    private final JsonMapper jsonMapper;
    private final RecordGenerationUseCase recordGeneration;

    public EntityGeneratedEventConsumer(
            JsonMapper jsonMapper,
            RecordGenerationUseCase recordGeneration) {

        this.jsonMapper = jsonMapper;
        this.recordGeneration = recordGeneration;
    }

    /** L'offset n'est validé qu'après le retour normal, donc après l'écriture en base. */
    @KafkaListener(topics = "${app.kafka.topic}")
    public void onMessage(String payload) {
        GenerationRecord generation = parse(payload).toRecord();

        if (recordGeneration.record(generation)) {
            log.info("Génération enregistrée : {} ({})",
                    generation.entityName(), generation.eventId());
        } else {
            log.info("Doublon ignoré : {}", generation.eventId());
        }
    }

    private EntityGeneratedMessage parse(String payload) {
        try {
            EntityGeneratedMessage message =
                    jsonMapper.readValue(payload, EntityGeneratedMessage.class);
            if (message == null) {
                throw new InvalidEventException("Message vide");
            }
            return message;
        } catch (JacksonException e) {
            throw new InvalidEventException("JSON invalide", e);
        }
    }
}
