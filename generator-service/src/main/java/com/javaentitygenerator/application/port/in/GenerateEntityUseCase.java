package com.javaentitygenerator.application.port.in;

import com.javaentitygenerator.domain.model.EntityDefinition;

public interface GenerateEntityUseCase {

    String generateEntity(EntityDefinition entity);
}
