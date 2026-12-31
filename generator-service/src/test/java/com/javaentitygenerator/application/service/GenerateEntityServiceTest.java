package com.javaentitygenerator.application.service;

import com.javaentitygenerator.application.port.out.EntityGeneratedEventPublisher;
import com.javaentitygenerator.domain.event.EntityGeneratedEvent;
import com.javaentitygenerator.domain.model.*;
import com.javaentitygenerator.domain.service.EntityGenerator;
import org.mockito.ArgumentCaptor;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GenerateEntityServiceTest {

    @Test
    void shouldGenerateEntityAndPublishEvent() {

        EntityGenerator generator = new EntityGenerator();

        EntityGeneratedEventPublisher publisher =
                mock(EntityGeneratedEventPublisher.class);

        GenerateEntityService service =
                new GenerateEntityService(generator, publisher);

        EntityDefinition student = new EntityDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        String result = service.generateEntity(student);

        assertTrue(result.contains("public class Student"));
        assertTrue(result.contains("private String name;"));

        ArgumentCaptor<EntityGeneratedEvent> captor =
                ArgumentCaptor.forClass(EntityGeneratedEvent.class);

        verify(publisher, times(1)).publish(captor.capture());

        EntityGeneratedEvent event = captor.getValue();

        assertEquals("Student", event.entityName());
        assertEquals(result, event.generatedCode());
        assertNotNull(event.occurredAt());
        assertNotNull(event.eventId());
    }
}
