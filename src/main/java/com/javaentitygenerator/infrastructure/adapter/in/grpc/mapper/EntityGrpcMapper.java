package com.javaentitygenerator.infrastructure.adapter.in.grpc.mapper;

import com.javaentitygenerator.domain.model.AggregateRootDefinition;
import com.javaentitygenerator.domain.model.FieldDefinition;
import com.javaentitygenerator.domain.model.FieldType;
import com.javaentitygenerator.grpc.GenerateEntityRequest;
import com.javaentitygenerator.grpc.GenerateEntityResponse;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/** Convertit les messages Protobuf en objets du domaine, et inversement. */
@Component
public class EntityGrpcMapper {

    public AggregateRootDefinition toDomain(GenerateEntityRequest request) {
        List<FieldDefinition> fields = request.getFieldsList().stream()
                .map(field -> new FieldDefinition(
                        field.getName(), toFieldType(field.getType())))
                .toList();

        return new AggregateRootDefinition(
                request.getAggregateName(),
                toFieldType(request.getIdType()),
                fields);
    }

    public GenerateEntityResponse toResponse(
            String aggregateName,
            String generatedCode) {

        return GenerateEntityResponse.newBuilder()
                .setAggregateName(aggregateName)
                .setGeneratedCode(generatedCode)
                .setStatus("SUCCESS")
                .build();
    }

    private FieldType toFieldType(String value) {
        return Arrays.stream(FieldType.values())
                .filter(type -> type.getJavaType().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Type non pris en charge : " + value));
    }
}
