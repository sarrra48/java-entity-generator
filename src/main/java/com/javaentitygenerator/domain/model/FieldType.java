package com.javaentitygenerator.domain.model;

public enum FieldType {
    STRING("String", null),
    INTEGER("Integer", null),
    LONG("Long", null),
    DOUBLE("Double", null),
    BOOLEAN("Boolean", null),
    BIG_DECIMAL("BigDecimal", "java.math.BigDecimal"),
    LOCAL_DATE("LocalDate", "java.time.LocalDate"),
    LOCAL_DATE_TIME("LocalDateTime", "java.time.LocalDateTime"),
    UUID("UUID", "java.util.UUID");

    private final String javaType;
    private final String importName;

    FieldType(String javaType, String importName) {
        this.javaType = javaType;
        this.importName = importName;
    }

    public String getJavaType() {
        return javaType;
    }

    public String getImportName() {
        return importName;
    }
}