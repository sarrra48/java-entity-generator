package com.javaentitygenerator.infrastructure.adapter.in.rest.exception;

public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
