package com.javaentitygenerator.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FieldDefinitionTest {

    @Test
    void shouldCreateValidField() {
        FieldDefinition field = new FieldDefinition("name", FieldType.STRING);

        assertEquals("name", field.name());
        assertEquals(FieldType.STRING, field.type());
    }

    @Test
    void shouldRejectEmptyFieldName() {
        assertThrows(IllegalArgumentException.class,
                () -> new FieldDefinition("", FieldType.STRING));
    }

    @Test
    void shouldRejectInvalidFieldName() {
        assertThrows(IllegalArgumentException.class,
                () -> new FieldDefinition("first-name", FieldType.STRING));
    }

    @Test
    void shouldRejectNullFieldType() {
        assertThrows(NullPointerException.class,
                () -> new FieldDefinition("name", null));
    }
}
