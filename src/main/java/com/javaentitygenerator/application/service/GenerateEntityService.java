package com.javaentitygenerator.application.service;

import com.javaentitygenerator.application.port.in.GenerateEntityUseCase;
import com.javaentitygenerator.application.port.out.EntityGeneratedEventPublisher;
import com.javaentitygenerator.domain.event.EntityGeneratedEvent;
import com.javaentitygenerator.domain.model.AggregateRootDefinition;
import com.javaentitygenerator.domain.service.EntityGenerator;

import java.time.Instant;

public class GenerateEntityService implements GenerateEntityUseCase {

    private final EntityGenerator entityGenerator;
    private final EntityGeneratedEventPublisher eventPublisher;

    public GenerateEntityService(
            EntityGenerator entityGenerator,
            EntityGeneratedEventPublisher eventPublisher) {

        this.entityGenerator = entityGenerator;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public String generateEntity(AggregateRootDefinition aggregate) {

        String generatedCode = entityGenerator.generate(aggregate);

        EntityGeneratedEvent event = new EntityGeneratedEvent(
                aggregate.getName(),
                aggregate.getIdType(),
                generatedCode,
                Instant.now()
        );

        eventPublisher.publish(event);

        return generatedCode;
    }
}