package com.javaentitygenerator.application.port.out;

import com.javaentitygenerator.domain.event.EntityGeneratedEvent;

public interface EntityGeneratedEventPublisher {

    void publish(EntityGeneratedEvent event);
}
