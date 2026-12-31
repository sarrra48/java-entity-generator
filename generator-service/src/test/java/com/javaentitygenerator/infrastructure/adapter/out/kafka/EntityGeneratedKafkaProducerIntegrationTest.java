package com.javaentitygenerator.infrastructure.adapter.out.kafka;

import com.javaentitygenerator.application.port.in.GenerateEntityUseCase;
import com.javaentitygenerator.domain.model.EntityDefinition;
import com.javaentitygenerator.domain.model.FieldType;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest(properties = {
        "app.kafka.enabled=true",
        "app.outbox.directory=target/test-outbox",
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"
})
@EmbeddedKafka(partitions = 1, topics = "entity-generated")
@DirtiesContext
class EntityGeneratedKafkaProducerIntegrationTest {

    @Autowired
    private GenerateEntityUseCase useCase;

    @Autowired
    private JsonMapper jsonMapper;

    @Value("${spring.embedded.kafka.brokers}")
    private String brokers;

    @Test
    void shouldPublishOneJsonEventPerGeneration() {
        useCase.generateEntity(new EntityDefinition("Commande", FieldType.UUID, List.of()));

        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        Map<String, Object> config = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, brokers,
                ConsumerConfig.GROUP_ID_CONFIG, "producer-test",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        try (var consumer = new KafkaConsumer<>(
                config, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of("entity-generated"));
            Instant deadline = Instant.now().plusSeconds(15);
            while (records.stream().noneMatch(r -> "Commande".equals(r.key()))
                    && Instant.now().isBefore(deadline)) {
                consumer.poll(Duration.ofMillis(200)).forEach(records::add);
            }
        }

        List<ConsumerRecord<String, String>> mine =
                records.stream().filter(r -> "Commande".equals(r.key())).toList();
        assertEquals(1, mine.size());

        JsonNode json = jsonMapper.readTree(mine.get(0).value());
        assertFalse(UUID.fromString(json.get("eventId").stringValue()).toString().isEmpty());
        assertEquals("ENTITY_GENERATED", json.get("eventType").stringValue());
        assertEquals("Commande", json.get("entityName").stringValue());
        assertEquals("UUID", json.get("idType").stringValue());
        assertEquals("SUCCESS", json.get("status").stringValue());
        assertFalse(json.has("generatedCode"));
    }
}
