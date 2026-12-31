package com.javaentitygenerator.infrastructure.adapter.out.event;

import com.javaentitygenerator.application.port.out.EntityGeneratedEventPublisher;
import com.javaentitygenerator.domain.event.EntityGeneratedEvent;

import org.springframework.stereotype.Component;

@Component
public class LoggingEntityGeneratedEventPublisher
        implements EntityGeneratedEventPublisher {

    @Override
    public void publish(EntityGeneratedEvent event) {
        System.out.println(
                "Entity generated successfully: " + event.entityName()
        );
    }
}
