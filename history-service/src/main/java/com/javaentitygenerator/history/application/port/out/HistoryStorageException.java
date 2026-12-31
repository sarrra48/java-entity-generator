package com.javaentitygenerator.history.application.port.out;

/** Stockage momentanément inutilisable : l'événement doit être retraité, pas rejeté. */
public class HistoryStorageException extends RuntimeException {

    public HistoryStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
