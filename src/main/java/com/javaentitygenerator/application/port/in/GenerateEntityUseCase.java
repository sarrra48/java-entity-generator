package com.javaentitygenerator.application.port.in;

import com.javaentitygenerator.domain.model.AggregateRootDefinition;

public interface GenerateEntityUseCase {

    String generateEntity(AggregateRootDefinition aggregate);
}
