package com.javaentitygenerator.history.infrastructure.adapter.in.kafka;

/** Événement qui ne pourra jamais être traité : envoyé directement au Dead Letter Topic. */
public class InvalidEventException extends RuntimeException {

    public InvalidEventException(String message) {
        super(message);
    }

    public InvalidEventException(String message, Throwable cause) {
        super(message, cause);
    }
}
