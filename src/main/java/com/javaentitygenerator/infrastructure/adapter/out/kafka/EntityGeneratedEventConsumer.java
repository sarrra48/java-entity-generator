package com.javaentitygenerator.infrastructure.adapter.out.kafka;

import com.javaentitygenerator.infrastructure.adapter.out.kafka.event.EntityGeneratedMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class EntityGeneratedEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(EntityGeneratedEventConsumer.class);
    private static final int HISTORY_SIZE = 100;

    private final JsonMapper jsonMapper;
    private final Deque<EntityGeneratedMessage> history = new ArrayDeque<>();

    public EntityGeneratedEventConsumer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "${app.kafka.topic}")
    public void onMessage(String payload) {
        EntityGeneratedMessage message =
                jsonMapper.readValue(payload, EntityGeneratedMessage.class);

        synchronized (history) {
            history.addLast(message);
            if (history.size() > HISTORY_SIZE) {
                history.removeFirst();
            }
        }

        log.info("""

                [Kafka Consumer]
                Event received: {}
                Aggregate: {}
                ID Type: {}
                Status: SUCCESS""",
                message.eventType(), message.aggregateName(), message.idType());
    }

    /** Historique en mémoire des dernières générations (perdu au redémarrage). */
    public List<EntityGeneratedMessage> history() {
        synchronized (history) {
            return List.copyOf(history);
        }
    }
}
