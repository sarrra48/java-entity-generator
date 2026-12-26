package com.javaentitygenerator.infrastructure.adapter.in.rest.mapper;

import com.javaentitygenerator.domain.model.AggregateRootDefinition;
import com.javaentitygenerator.domain.model.FieldDefinition;
import com.javaentitygenerator.domain.model.FieldType;
import com.javaentitygenerator.infrastructure.adapter.in.rest.exception.InvalidRequestException;
import com.javaentitygenerator.infrastructure.adapter.in.rest.request.GenerateEntityRequest;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/** Convertit une requête REST (chaînes de caractères) en objets du domaine. */
@Component
public class EntityRequestMapper {

    public AggregateRootDefinition toDomain(GenerateEntityRequest request) {
        FieldType idType = toFieldType(request.idType());

        try {
            List<FieldDefinition> fields = request.fields().stream()
                    .map(field -> new FieldDefinition(
                            field.name(), toFieldType(field.type())))
                    .toList();

            return new AggregateRootDefinition(
                    request.aggregateName(), idType, fields);

        } catch (IllegalArgumentException e) {
            // Règle métier violée : c'est une erreur du client (HTTP 400).
            throw new InvalidRequestException(e.getMessage());
        }
    }

    private FieldType toFieldType(String value) {
        return Arrays.stream(FieldType.values())
                .filter(type -> type.getJavaType().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new InvalidRequestException(
                        "Type non pris en charge : " + value));
    }
}
