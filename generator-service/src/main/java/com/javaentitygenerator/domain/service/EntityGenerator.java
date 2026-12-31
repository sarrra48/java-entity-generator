package com.javaentitygenerator.domain.service;

import com.javaentitygenerator.domain.model.EntityDefinition;
import com.javaentitygenerator.domain.model.FieldDefinition;
import com.javaentitygenerator.domain.model.FieldType;

import java.util.LinkedHashSet;
import java.util.Set;

public class EntityGenerator {

    public String generate(EntityDefinition entity) {
        StringBuilder code = new StringBuilder();

        // Collect required imports
        Set<String> imports = new LinkedHashSet<>();

        addImport(imports, entity.getIdType());

        for (FieldDefinition field : entity.getFields()) {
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
                .append(entity.getName())
                .append(" {\n\n");

        // Generate ID
        String idType = entity.getIdType().getJavaType();

        code.append("    private ")
                .append(idType)
                .append(" id;\n");

        // Generate fields
        for (FieldDefinition field : entity.getFields()) {
            code.append("    private ")
                    .append(field.type().getJavaType())
                    .append(" ")
                    .append(field.name())
                    .append(";\n");
        }

        // Generate constructor (only once)
        appendConstructor(code, entity);

        // Generate ID getter and setter
        appendGetterAndSetter(code, idType, "id");

        // Generate field getters and setters
        for (FieldDefinition field : entity.getFields()) {
            appendGetterAndSetter(
                    code,
                    field.type().getJavaType(),
                    field.name()
            );
        }

        code.append("}");

        return code.toString();
    }

    //constructor
    private void appendConstructor(
            StringBuilder code,
            EntityDefinition entity) {

        code.append("\n    public ")
                .append(entity.getName())
                .append("(");

        code.append(entity.getIdType().getJavaType())
                .append(" id");

        for (FieldDefinition field : entity.getFields()) {
            code.append(", ")
                    .append(field.type().getJavaType())
                    .append(" ")
                    .append(field.name());
        }

        code.append(") {\n");

        code.append("        this.id = id;\n");

        for (FieldDefinition field : entity.getFields()) {
            code.append("        this.")
                    .append(field.name())
                    .append(" = ")
                    .append(field.name())
                    .append(";\n");
        }

        code.append("    }\n");
    }

    //getters and setters
    private void appendGetterAndSetter(
            StringBuilder code,
            String type,
            String fieldName) {

        String capitalizedName = Character.toUpperCase(fieldName.charAt(0))
                + fieldName.substring(1);

        // Getter
        code.append("\n    public ")
                .append(type)
                .append(" get")
                .append(capitalizedName)
                .append("() {\n")
                .append("        return ")
                .append(fieldName)
                .append(";\n")
                .append("    }\n");

        // Setter
        code.append("\n    public void set")
                .append(capitalizedName)
                .append("(")
                .append(type)
                .append(" ")
                .append(fieldName)
                .append(") {\n")
                .append("        this.")
                .append(fieldName)
                .append(" = ")
                .append(fieldName)
                .append(";\n")
                .append("    }\n");
    }

    private void addImport(Set<String> imports, FieldType type) {
        if (type.getImportName() != null) {
            imports.add(type.getImportName());
        }
    }
}