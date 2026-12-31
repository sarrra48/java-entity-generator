package com.javaentitygenerator.client;

import com.javaentitygenerator.grpc.EntityGeneratorServiceGrpc;
import com.javaentitygenerator.grpc.GenerateEntityRequest;
import com.javaentitygenerator.grpc.GenerateEntityResponse;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Vraie communication réseau contre un serveur de test local. */
class GrpcClientApplicationTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();
    private Server server;

    @BeforeEach
    void startServer() throws Exception {
        server = ServerBuilder.forPort(0).addService(new FakeService()).build().start();
    }

    @AfterEach
    void stopServer() {
        server.shutdownNow();
    }

    @Test
    void shouldSendRequestAndPrintGeneratedCode() {
        assertEquals(0, run(server.getPort(), "Client", "Long", "nom:String"));
        assertTrue(text(out).contains("Long/nom:String"));
    }

    @Test
    void shouldReportServerErrors() {
        assertEquals(1, run(server.getPort(), "invalid", "Long"));
        assertTrue(text(err).contains("INVALID_ARGUMENT"));
    }

    @Test
    void shouldReportTimeout() {
        assertEquals(1, run(server.getPort(), "Slow", "Long"));
        assertTrue(text(err).contains("DEADLINE_EXCEEDED"));
    }

    @Test
    void shouldReportConnectionError() throws Exception {
        int port = server.getPort();
        server.shutdownNow().awaitTermination();

        assertEquals(1, run(port, "Client", "Long"));
        assertTrue(text(err).contains("UNAVAILABLE"));
    }

    @Test
    void shouldRequireConfigurationAndValidArguments() {
        var stream = new PrintStream(err, true, StandardCharsets.UTF_8);
        assertEquals(2, GrpcClientApplication.run(new String[0], Map.of(), stream, stream));
        assertEquals(2, run(server.getPort(), "Client", "Long", "sansType"));
    }

    private int run(int port, String... args) {
        return GrpcClientApplication.run(args,
                Map.of("GRPC_SERVER_HOST", "localhost",
                        "GRPC_SERVER_PORT", String.valueOf(port),
                        "GRPC_TIMEOUT_SECONDS", "2"),
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    private static String text(ByteArrayOutputStream stream) {
        return stream.toString(StandardCharsets.UTF_8);
    }

    private static class FakeService
            extends EntityGeneratorServiceGrpc.EntityGeneratorServiceImplBase {

        @Override
        public void generateEntity(
                GenerateEntityRequest request,
                StreamObserver<GenerateEntityResponse> observer) {

            if ("Slow".equals(request.getEntityName())) {
                return; // ne répond jamais
            }
            if ("invalid".equals(request.getEntityName())) {
                observer.onError(Status.INVALID_ARGUMENT
                        .withDescription("Invalid entity name").asRuntimeException());
                return;
            }
            observer.onNext(GenerateEntityResponse.newBuilder()
                    .setEntityName(request.getEntityName())
                    .setStatus("SUCCESS")
                    .setGeneratedCode(request.getIdType() + "/"
                            + request.getFields(0).getName() + ":" + request.getFields(0).getType())
                    .build());
            observer.onCompleted();
        }
    }
}
