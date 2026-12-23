package com.javaentitygenerator.domain.service;

import com.javaentitygenerator.domain.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntityGeneratorTest {

    private final EntityGenerator generator = new EntityGenerator();

    @Test
    void shouldGenerateJavaClass() {
        AggregateRootDefinition student = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(
                        new FieldDefinition("name", FieldType.STRING),
                        new FieldDefinition("age", FieldType.INTEGER)
                )
        );

        String result = generator.generate(student);

        assertTrue(result.contains("public class Student"));
        assertTrue(result.contains("private Long id;"));
        assertTrue(result.contains("private String name;"));
        assertTrue(result.contains("private Integer age;"));
    }
}
