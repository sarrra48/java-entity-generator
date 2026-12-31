package com.javaentitygenerator.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class EntityDefinition {

    private final String name;
    private final FieldType idType;
    private final List<FieldDefinition> fields;

    public EntityDefinition(
            String name,
            FieldType idType,
            List<FieldDefinition> fields
    ) {
        if (name == null || !name.matches("[A-Z][a-zA-Z0-9]*")) {
            throw new IllegalArgumentException(
                    "Invalid entity name"
            );
        }

        this.idType = Objects.requireNonNull(
                idType, "ID type cannot be null"
        );

        if (fields == null) {
            throw new IllegalArgumentException(
                    "Fields cannot be null"
            );
        }

        this.name = name;
        this.fields = new ArrayList<>();

        for (FieldDefinition field : fields) {
            addField(field);
        }
    }

    public void addField(FieldDefinition field) {
        Objects.requireNonNull(field, "Field cannot be null");

        boolean alreadyExists = fields.stream()
                .anyMatch(existing ->
                        existing.name().equalsIgnoreCase(field.name()));

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Duplicate field: " + field.name()
            );
        }

        if (field.name().equalsIgnoreCase("id")) {
            throw new IllegalArgumentException(
                    "Field name 'id' is reserved"
            );
        }

        fields.add(field);
    }

    public String getName() {return name;}

    public FieldType getIdType() {
        return idType;
    }

    public List<FieldDefinition> getFields() {
        return Collections.unmodifiableList(fields);
    }
}
