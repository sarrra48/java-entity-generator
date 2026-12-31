package com.javaentitygenerator.domain.model;

import java.util.Objects;

public record FieldDefinition(
        String name,
        FieldType type
) {

    public FieldDefinition {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Field name cannot be empty"
            );
        }

        if (!name.matches("[a-zA-Z][a-zA-Z0-9]*")) {
            throw new IllegalArgumentException(
                    "Invalid field name: " + name
            );
        }

        Objects.requireNonNull(type, "Field type cannot be null");
    }
}
