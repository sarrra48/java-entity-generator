package com.javaentitygenerator.infrastructure.adapter.out.kafka.outbox;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FileOutboxTest {

    @TempDir
    Path directory;

    private final AtomicBoolean brokerUp = new AtomicBoolean(false);
    private final List<String> sent = new CopyOnWriteArrayList<>();

    private final MessageSender sender = (key, payload) -> {
        if (!brokerUp.get()) {
            return CompletableFuture.failedFuture(new IllegalStateException("broker down"));
        }
        sent.add(key + "=" + payload);
        return CompletableFuture.completedFuture(null);
    };

    @Test
    void shouldKeepEventWhileBrokerIsDownAndSendItAfterRestart() throws Exception {
        try (FileOutbox outbox = new FileOutbox(directory, sender, Duration.ofSeconds(1))) {
            outbox.add("event-1", "Commande", "{\"a\":1}");
            outbox.flush();
            assertEquals(1, outbox.pending().size());
        }

        brokerUp.set(true);
        try (FileOutbox restarted = new FileOutbox(directory, sender, Duration.ofSeconds(1))) {
            restarted.flush();
            restarted.flush();

            assertEquals(List.of("Commande={\"a\":1}"), sent);
            assertEquals(0, restarted.pending().size());
        }
    }

    @Test
    void shouldRetryAutomatically() throws Exception {
        try (FileOutbox outbox = new FileOutbox(directory, sender, Duration.ofSeconds(1))) {
            outbox.start(Duration.ofMillis(20));
            outbox.add("event-2", "Client", "{}");
            brokerUp.set(true);

            for (int i = 0; i < 200 && !outbox.pending().isEmpty(); i++) {
                Thread.sleep(10);
            }
            assertEquals(List.of("Client={}"), sent);
        }
    }
}
