package com.javaentitygenerator.infrastructure.adapter.in.rest.response;

public record ErrorResponse(
        String status,
        String message
) {

    public static ErrorResponse of(String message) {
        return new ErrorResponse("ERROR", message);
    }
}
