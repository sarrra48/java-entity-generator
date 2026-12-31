package com.javaentitygenerator.infrastructure.adapter.out.kafka.outbox;

import java.util.concurrent.CompletableFuture;

/** Envoi d'un message au broker ; le futur se termine quand le broker a acquitté. */
@FunctionalInterface
public interface MessageSender {

    CompletableFuture<?> send(String key, String payload);
}
