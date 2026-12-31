package com.javaentitygenerator.infrastructure.adapter.out.kafka;

import com.javaentitygenerator.application.port.out.EntityGeneratedEventPublisher;
import com.javaentitygenerator.domain.event.EntityGeneratedEvent;
import com.javaentitygenerator.infrastructure.adapter.out.kafka.event.EntityGeneratedMessage;
import com.javaentitygenerator.infrastructure.adapter.out.kafka.outbox.FileOutbox;

import jakarta.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

/** Prend le pas (@Primary) sur le publisher de logs tant que Kafka est activé. */
@Component
@Primary
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class EntityGeneratedKafkaPublisher implements EntityGeneratedEventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(EntityGeneratedKafkaPublisher.class);

    private final JsonMapper jsonMapper;
    private final FileOutbox outbox;

    public EntityGeneratedKafkaPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper,
            @Value("${app.kafka.topic}") String topic,
            @Value("${app.outbox.directory:data/outbox}") String outboxDirectory,
            @Value("${app.outbox.retry-interval-ms:5000}") long retryIntervalMs) {

        this.jsonMapper = jsonMapper;
        this.outbox = new FileOutbox(
                Path.of(outboxDirectory),
                (key, payload) -> kafkaTemplate.send(topic, key, payload),
                Duration.ofSeconds(15));
        this.outbox.start(Duration.ofMillis(retryIntervalMs));
    }

    @Override
    public void publish(EntityGeneratedEvent event) {
        String payload = jsonMapper.writeValueAsString(EntityGeneratedMessage.from(event));

        // Une panne de publication ne doit pas faire échouer une génération réussie.
        try {
            outbox.add(event.eventId().toString(), event.entityName(), payload);
        } catch (IOException e) {
            log.error("Événement NON publié (outbox inaccessible), à rejouer : {}", payload, e);
        }
    }

    @PreDestroy
    void close() {
        outbox.close();
    }
}
