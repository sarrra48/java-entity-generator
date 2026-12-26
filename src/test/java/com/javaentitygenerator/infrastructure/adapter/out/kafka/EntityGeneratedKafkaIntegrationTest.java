package com.javaentitygenerator.infrastructure.adapter.out.kafka;

import com.javaentitygenerator.application.port.in.GenerateEntityUseCase;
import com.javaentitygenerator.domain.model.AggregateRootDefinition;
import com.javaentitygenerator.domain.model.FieldType;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "app.kafka.enabled=true",
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"
})
@EmbeddedKafka(partitions = 1, topics = "entity-generated")
@DirtiesContext
class EntityGeneratedKafkaIntegrationTest {

    @Autowired
    private GenerateEntityUseCase useCase;

    @Autowired
    private EntityGeneratedEventConsumer consumer;

    @Test
    void shouldPublishAndConsumeEvent() throws InterruptedException {
        useCase.generateEntity(
                new AggregateRootDefinition("Commande", FieldType.UUID, List.of()));

        Instant deadline = Instant.now().plus(Duration.ofSeconds(15));
        while (consumer.history().isEmpty() && Instant.now().isBefore(deadline)) {
            Thread.sleep(100);
        }

        assertEquals(1, consumer.history().size());
        assertEquals("Commande", consumer.history().get(0).aggregateName());
        assertEquals("UUID", consumer.history().get(0).idType());
    }
}
