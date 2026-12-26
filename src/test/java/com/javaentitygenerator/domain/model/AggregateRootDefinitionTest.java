package com.javaentitygenerator.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AggregateRootDefinitionTest {

    @Test
    void shouldCreateValidAggregate() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        assertEquals("Student", aggregate.getName());
        assertEquals(FieldType.LONG, aggregate.getIdType());
        assertEquals(1, aggregate.getFields().size());
    }

    @Test
    void shouldRejectDuplicateFields() {
        assertThrows(IllegalArgumentException.class, () ->
                new AggregateRootDefinition(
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
                new AggregateRootDefinition(
                        "Student",
                        FieldType.LONG,
                        List.of(new FieldDefinition("id", FieldType.STRING))
                )
        );
    }

    @Test
    void shouldRejectInvalidAggregateName() {
        assertThrows(IllegalArgumentException.class, () ->
                new AggregateRootDefinition(
                        "student",
                        FieldType.LONG,
                        List.of()
                )
        );
    }

    @Test
    void shouldRejectFieldsWithSameNameIgnoringCase() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> aggregate.addField(
                        new FieldDefinition("Name", FieldType.STRING)
                )
        );
    }
}
