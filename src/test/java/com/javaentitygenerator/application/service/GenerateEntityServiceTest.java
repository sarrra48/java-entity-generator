package com.javaentitygenerator.application.service;

import com.javaentitygenerator.application.port.out.EntityGeneratedEventPublisher;
import com.javaentitygenerator.domain.event.EntityGeneratedEvent;
import com.javaentitygenerator.domain.model.*;
import com.javaentitygenerator.domain.service.EntityGenerator;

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

        AggregateRootDefinition student = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        String result = service.generateEntity(student);

        assertTrue(result.contains("public class Student"));
        assertTrue(result.contains("private String name;"));

        verify(publisher, times(1))
                .publish(any(EntityGeneratedEvent.class));
    }
}
