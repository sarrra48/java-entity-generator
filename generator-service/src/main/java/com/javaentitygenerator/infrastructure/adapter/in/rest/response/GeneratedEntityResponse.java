package com.javaentitygenerator.infrastructure.adapter.in.rest.response;

public record GeneratedEntityResponse(
        String entityName,
        String language,
        String generatedCode,
        String status
) {

    public static GeneratedEntityResponse success(
            String entityName,
            String generatedCode) {

        return new GeneratedEntityResponse(
                entityName, "Java", generatedCode, "SUCCESS");
    }
}
