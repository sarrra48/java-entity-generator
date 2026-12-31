package com.javaentitygenerator.infrastructure.adapter.in.grpc.mapper;

import com.javaentitygenerator.domain.model.EntityDefinition;
import com.javaentitygenerator.domain.model.FieldDefinition;
import com.javaentitygenerator.domain.model.FieldType;
import com.javaentitygenerator.grpc.GenerateEntityRequest;
import com.javaentitygenerator.grpc.GenerateEntityResponse;

import org.springframework.stereotype.Component;

import java.util.List;

/** Convertit les messages Protobuf en objets du domaine, et inversement. */
@Component
public class EntityGrpcMapper {

    public EntityDefinition toDomain(GenerateEntityRequest request) {
        List<FieldDefinition> fields = request.getFieldsList().stream()
                .map(field -> new FieldDefinition(
                        field.getName(), FieldType.fromJavaType(field.getType())))
                .toList();

        return new EntityDefinition(
                request.getEntityName(),
                FieldType.fromJavaType(request.getIdType()),
                fields);
    }

    public GenerateEntityResponse toResponse(
            String entityName,
            String generatedCode) {

        return GenerateEntityResponse.newBuilder()
                .setEntityName(entityName)
                .setGeneratedCode(generatedCode)
                .setStatus("SUCCESS")
                .build();
    }
}
