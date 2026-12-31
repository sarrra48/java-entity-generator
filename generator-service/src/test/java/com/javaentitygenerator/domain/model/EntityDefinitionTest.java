package com.javaentitygenerator.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntityDefinitionTest {

    @Test
    void shouldCreateValidEntity() {
        EntityDefinition entity = new EntityDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        assertEquals("Student", entity.getName());
        assertEquals(FieldType.LONG, entity.getIdType());
        assertEquals(1, entity.getFields().size());
    }

    @Test
    void shouldRejectDuplicateFields() {
        assertThrows(IllegalArgumentException.class, () ->
                new EntityDefinition(
                        "Student",
                        FieldType.LONG,
                        List.of(
                                new FieldDefinition("name", FieldType.STRING),
                                new FieldDefinition("name", FieldType.INTEGER)
                        )
                )
        );
    }

    @Test
    void shouldRejectReservedIdField() {
        assertThrows(IllegalArgumentException.class, () ->
                new EntityDefinition(
                        "Student",
                        FieldType.LONG,
                        List.of(new FieldDefinition("id", FieldType.STRING))
                )
        );
    }

    @Test
    void shouldRejectInvalidEntityName() {
        assertThrows(IllegalArgumentException.class, () ->
                new EntityDefinition(
                        "student",
                        FieldType.LONG,
                        List.of()
                )
        );
    }

    @Test
    void shouldRejectFieldsWithSameNameIgnoringCase() {
        EntityDefinition entity = new EntityDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> entity.addField(
                        new FieldDefinition("Name", FieldType.STRING)
                )
        );
    }
}
