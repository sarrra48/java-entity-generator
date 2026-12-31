package com.javaentitygenerator.client;

import com.javaentitygenerator.grpc.EntityGeneratorServiceGrpc;
import com.javaentitygenerator.grpc.GenerateEntityRequest;
import com.javaentitygenerator.grpc.GenerateEntityResponse;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/** Client gRPC du générateur. Le canal est fermé par {@link #close()}. */
public class EntityGeneratorClient implements AutoCloseable {

    private final ManagedChannel channel;
    private final Duration timeout;

    public EntityGeneratorClient(String host, int port, Duration timeout) {
        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext() // démonstration locale : pas de TLS
                .build();
        this.timeout = timeout;
    }

    public GenerateEntityResponse generate(GenerateEntityRequest request) {
        // Le délai est propre à chaque appel.
        return EntityGeneratorServiceGrpc.newBlockingStub(channel)
                .withDeadlineAfter(timeout.toMillis(), TimeUnit.MILLISECONDS)
                .generateEntity(request);
    }

    @Override
    public void close() {
        channel.shutdown();
        try {
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        } catch (InterruptedException e) {
            channel.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
