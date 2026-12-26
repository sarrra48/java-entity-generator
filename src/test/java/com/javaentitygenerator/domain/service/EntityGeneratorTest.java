package com.javaentitygenerator.domain.service;

import com.javaentitygenerator.domain.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntityGeneratorTest {

    private final EntityGenerator generator = new EntityGenerator();

    @Test
    void shouldGenerateClassWithIdAndFields() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(
                        new FieldDefinition("name", FieldType.STRING),
                        new FieldDefinition("age", FieldType.INTEGER)
                )
        );

        String result = generator.generate(aggregate);

        assertTrue(result.contains("public class Student"));
        assertTrue(result.contains("private Long id;"));
        assertTrue(result.contains("private String name;"));
        assertTrue(result.contains("private Integer age;"));
    }

    @Test
    void shouldGenerateCorrectJavaTypes() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Product",
                FieldType.UUID,
                List.of(
                        new FieldDefinition("price", FieldType.BIG_DECIMAL),
                        new FieldDefinition("available", FieldType.BOOLEAN)
                )
        );

        String result = generator.generate(aggregate);

        assertTrue(result.contains("private UUID id;"));
        assertTrue(result.contains("private BigDecimal price;"));
        assertTrue(result.contains("private Boolean available;"));
    }

    @Test
    void shouldGenerateClassWithoutAdditionalFields() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Category",
                FieldType.LONG,
                List.of()
        );

        String result = generator.generate(aggregate);

        assertTrue(result.contains("public class Category"));
        assertTrue(result.contains("private Long id;"));
    }

    @Test
    void shouldGenerateRequiredImports() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.UUID,
                List.of(
                        new FieldDefinition("birthDate", FieldType.LOCAL_DATE),
                        new FieldDefinition("salary", FieldType.BIG_DECIMAL)
                )
        );

        String result = generator.generate(aggregate);

        assertTrue(result.contains("import java.util.UUID;"));
        assertTrue(result.contains("import java.time.LocalDate;"));
        assertTrue(result.contains("import java.math.BigDecimal;"));
    }

    @Test
    void shouldNotGenerateDuplicateImports() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.UUID,
                List.of(
                        new FieldDefinition("secondaryId", FieldType.UUID)
                )
        );

        String result = generator.generate(aggregate);

        int occurrences = result.split("import java.util.UUID;", -1).length - 1;

        assertEquals(1, occurrences);
    }

    @Test
    void shouldNotGenerateImportsForJavaLangTypes() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(
                        new FieldDefinition("name", FieldType.STRING),
                        new FieldDefinition("age", FieldType.INTEGER)
                )
        );

        String result = generator.generate(aggregate);

        assertFalse(result.contains("import java.lang."));
    }

    @Test
    void shouldGenerateGetters() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        String result = generator.generate(aggregate);

        assertTrue(result.contains("public Long getId()"));
        assertTrue(result.contains("return id;"));

        assertTrue(result.contains("public String getName()"));
        assertTrue(result.contains("return name;"));
    }

    @Test
    void shouldGenerateSetters() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        String result = generator.generate(aggregate);

        assertTrue(result.contains("public void setId(Long id)"));
        assertTrue(result.contains("this.id = id;"));

        assertTrue(result.contains("public void setName(String name)"));
        assertTrue(result.contains("this.name = name;"));
    }

    @Test
    void shouldGenerateConstructor() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Student",
                FieldType.LONG,
                List.of(new FieldDefinition("name", FieldType.STRING))
        );

        String result = generator.generate(aggregate);

        assertTrue(result.contains("public Student(Long id, String name)"));
        assertTrue(result.contains("this.id = id;"));
        assertTrue(result.contains("this.name = name;"));
    }

    @Test
    void shouldGenerateConstructorWithoutAdditionalFields() {
        AggregateRootDefinition aggregate = new AggregateRootDefinition(
                "Category",
                FieldType.LONG,
                List.of()
        );

        String result = generator.generate(aggregate);

        assertTrue(result.contains("public Category(Long id)"));
        assertTrue(result.contains("this.id = id;"));
    }
}