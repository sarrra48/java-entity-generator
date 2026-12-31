package com.javaentitygenerator.infrastructure.adapter.out.kafka.outbox;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;

/**
 * Boîte d'envoi sur disque : chaque événement est écrit dans un fichier, supprimé
 * seulement après l'acquittement du broker. Une panne Kafka ou un redémarrage ne
 * perd donc pas l'événement (livraison « au moins une fois » : le consommateur
 * doit être idempotent).
 *
 * <p>Un seul processus doit utiliser un répertoire donné.
 */
public class FileOutbox implements AutoCloseable {

    private static final System.Logger log = System.getLogger(FileOutbox.class.getName());
    private static final String SUFFIX = ".msg";
    private static final String SEPARATOR = "\n";

    private final Path directory;
    private final MessageSender sender;
    private final Duration sendTimeout;
    private final ScheduledExecutorService executor =
            Executors.newSingleThreadScheduledExecutor();

    public FileOutbox(Path directory, MessageSender sender, Duration sendTimeout) {
        this.directory = directory;
        this.sender = sender;
        this.sendTimeout = sendTimeout;
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new UncheckedIOException("Outbox inaccessible : " + directory, e);
        }
    }

    /** Relance périodiquement les événements en attente. */
    public void start(Duration retryInterval) {
        executor.scheduleWithFixedDelay(
                this::flush, 0, retryInterval.toMillis(), TimeUnit.MILLISECONDS);
    }

    /** Enregistre l'événement puis demande son envoi sans bloquer l'appelant. */
    public void add(String eventId, String key, String payload) throws IOException {
        String name = "%013d-%s".formatted(System.currentTimeMillis(), eventId);
        Path temporary = directory.resolve(name + ".tmp");
        Files.writeString(temporary, key + SEPARATOR + payload, StandardCharsets.UTF_8);
        Files.move(temporary, directory.resolve(name + SUFFIX), StandardCopyOption.ATOMIC_MOVE);
        executor.execute(this::flush);
    }

    /** Envoie les événements en attente, du plus ancien au plus récent. */
    public synchronized void flush() {
        try {
            for (Path file : pending()) {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                int split = content.indexOf(SEPARATOR);
                sender.send(content.substring(0, split), content.substring(split + 1))
                        .get(sendTimeout.toMillis(), TimeUnit.MILLISECONDS);
                Files.delete(file);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException | IOException | RuntimeException e) {
            // Exception capturée ici : sinon la tâche périodique s'arrêterait.
            log.log(System.Logger.Level.ERROR,
                    "Publication impossible, événement conservé dans " + directory, e);
        }
    }

    public List<Path> pending() throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(file -> file.toString().endsWith(SUFFIX)).sorted().toList();
        }
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }
}
