package com.javaentitygenerator.infrastructure.adapter.in.rest.response;

public record GeneratedEntityResponse(
        String aggregateName,
        String language,
        String generatedCode,
        String status
) {

    public static GeneratedEntityResponse success(
            String aggregateName,
            String generatedCode) {

        return new GeneratedEntityResponse(
                aggregateName, "Java", generatedCode, "SUCCESS");
    }
}
