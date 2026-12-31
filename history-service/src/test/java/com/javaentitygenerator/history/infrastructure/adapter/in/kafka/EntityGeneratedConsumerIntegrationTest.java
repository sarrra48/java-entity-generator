package com.javaentitygenerator.history.infrastructure.adapter.in.kafka;

import com.javaentitygenerator.history.application.port.in.QueryHistoryUseCase;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.listener.auto-startup=true",
        "spring.kafka.admin.auto-create=true",
        "spring.datasource.url=jdbc:h2:mem:consumer-it;DB_CLOSE_DELAY=-1"
})
@EmbeddedKafka(partitions = 1, topics = {"entity-generated", "entity-generated.DLT"})
@DirtiesContext
class EntityGeneratedConsumerIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private QueryHistoryUseCase queryHistory;

    @Value("${spring.embedded.kafka.brokers}")
    private String brokers;

    @Test
    void shouldStoreOnceAndSendInvalidEventToDeadLetterTopic() throws Exception {
        String event = """
                {"eventId":"%s","eventType":"ENTITY_GENERATED","schemaVersion":1,
                 "entityName":"Commande","idType":"UUID","status":"SUCCESS",
                 "timestamp":"2026-12-30T10:00:00Z"}
                """;
        String duplicated = event.formatted(UUID.randomUUID());

        kafkaTemplate.send("entity-generated", duplicated).get();
        kafkaTemplate.send("entity-generated", duplicated).get();
        kafkaTemplate.send("entity-generated", "{pas du json").get();
        // Envoyé en dernier : une fois stocké, les précédents ont été traités.
        kafkaTemplate.send("entity-generated", event.formatted(UUID.randomUUID())).get();

        Instant deadline = Instant.now().plusSeconds(20);
        while (queryHistory.latest(10).size() < 2 && Instant.now().isBefore(deadline)) {
            Thread.sleep(100);
        }
        assertEquals(2, queryHistory.latest(10).size());

        Map<String, Object> config = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, brokers,
                ConsumerConfig.GROUP_ID_CONFIG, "dlt-test",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        List<String> deadLetters = new ArrayList<>();
        try (var consumer = new KafkaConsumer<>(
                config, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of("entity-generated.DLT"));
            deadline = Instant.now().plusSeconds(15);
            while (deadLetters.isEmpty() && Instant.now().isBefore(deadline)) {
                consumer.poll(Duration.ofMillis(200))
                        .forEach(record -> deadLetters.add(record.value()));
            }
        }
        assertEquals(List.of("{pas du json"), deadLetters);
    }
}
