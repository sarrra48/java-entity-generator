package com.javaentitygenerator.domain.service;

import com.javaentitygenerator.domain.model.AggregateRootDefinition;
import com.javaentitygenerator.domain.model.FieldDefinition;

public class EntityGenerator {

    public String generate(AggregateRootDefinition aggregate) {
        StringBuilder code = new StringBuilder();

        code.append("public class ")
            .append(aggregate.getName())
            .append(" {\n\n");

        // Generate ID field
        code.append("    private ")
            .append(aggregate.getIdType().getJavaType())
            .append(" id;\n");

        // Generate other fields
        for (FieldDefinition field : aggregate.getFields()) {
            code.append("    private ")
                .append(field.type().getJavaType())
                .append(" ")
                .append(field.name())
                .append(";\n");
        }

        code.append("}");

        return code.toString();
    }
}
