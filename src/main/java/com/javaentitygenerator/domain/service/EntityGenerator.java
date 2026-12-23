package com.javaentitygenerator.domain.service;

import com.javaentitygenerator.domain.model.AggregateRootDefinition;
import com.javaentitygenerator.domain.model.FieldDefinition;
import com.javaentitygenerator.domain.model.FieldType;

import java.util.LinkedHashSet;
import java.util.Set;

public class EntityGenerator {

    public String generate(AggregateRootDefinition aggregate) {
        StringBuilder code = new StringBuilder();

        // Collect required imports
        Set<String> imports = new LinkedHashSet<>();

        addImport(imports, aggregate.getIdType());

        for (FieldDefinition field : aggregate.getFields()) {
            addImport(imports, field.type());
        }

        // Generate import statements
        for (String importName : imports) {
            code.append("import ")
                    .append(importName)
                    .append(";\n");
        }

        if (!imports.isEmpty()) {
            code.append("\n");
        }

        // Generate class
        code.append("public class ")
                .append(aggregate.getName())
                .append(" {\n\n");

        code.append("    private ")
                .append(aggregate.getIdType().getJavaType())
                .append(" id;\n");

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

    private void addImport(Set<String> imports, FieldType type) {
        if (type.getImportName() != null) {
            imports.add(type.getImportName());
        }
    }
}