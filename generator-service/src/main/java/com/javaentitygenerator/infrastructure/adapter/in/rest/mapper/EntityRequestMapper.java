package com.javaentitygenerator.infrastructure.adapter.in.rest.mapper;

import com.javaentitygenerator.domain.model.EntityDefinition;
import com.javaentitygenerator.domain.model.FieldDefinition;
import com.javaentitygenerator.domain.model.FieldType;
import com.javaentitygenerator.infrastructure.adapter.in.rest.exception.InvalidRequestException;
import com.javaentitygenerator.infrastructure.adapter.in.rest.request.GenerateEntityRequest;

import org.springframework.stereotype.Component;

import java.util.List;

/** Convertit une requête REST (chaînes de caractères) en objets du domaine. */
@Component
public class EntityRequestMapper {

    public EntityDefinition toDomain(GenerateEntityRequest request) {
        try {
            FieldType idType = FieldType.fromJavaType(request.idType());

            List<FieldDefinition> fields = request.fields().stream()
                    .map(field -> new FieldDefinition(
                            field.name(), FieldType.fromJavaType(field.type())))
                    .toList();

            return new EntityDefinition(
                    request.entityName(), idType, fields);

        } catch (IllegalArgumentException e) {
            // Règle métier violée : c'est une erreur du client (HTTP 400).
            throw new InvalidRequestException(e.getMessage());
        }
    }
}
