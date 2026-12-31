package com.javaentitygenerator.infrastructure.adapter.in.rest;

import com.javaentitygenerator.application.port.in.GenerateEntityUseCase;
import com.javaentitygenerator.domain.model.EntityDefinition;
import com.javaentitygenerator.domain.model.FieldType;
import com.javaentitygenerator.infrastructure.adapter.in.rest.mapper.EntityRequestMapper;
import com.javaentitygenerator.infrastructure.adapter.in.rest.request.GenerateEntityRequest;
import com.javaentitygenerator.infrastructure.adapter.in.rest.response.GeneratedEntityResponse;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/entities")
public class EntityGeneratorController {

    private final GenerateEntityUseCase generateEntityUseCase;
    private final EntityRequestMapper mapper;

    public EntityGeneratorController(
            GenerateEntityUseCase generateEntityUseCase,
            EntityRequestMapper mapper) {

        this.generateEntityUseCase = generateEntityUseCase;
        this.mapper = mapper;
    }

    @PostMapping("/generate")
    public GeneratedEntityResponse generate(
            @Valid @RequestBody GenerateEntityRequest request) {

        EntityDefinition entity = mapper.toDomain(request);

        String generatedCode = generateEntityUseCase.generateEntity(entity);

        return GeneratedEntityResponse.success(entity.getName(), generatedCode);
    }

    @GetMapping("/field-types")
    public List<String> fieldTypes() {
        return Arrays.stream(FieldType.values())
                .map(FieldType::getJavaType)
                .toList();
    }
}
