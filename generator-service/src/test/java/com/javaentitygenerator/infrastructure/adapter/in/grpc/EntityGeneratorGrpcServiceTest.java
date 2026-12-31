package com.javaentitygenerator.infrastructure.adapter.in.grpc;

import com.javaentitygenerator.application.service.GenerateEntityService;
import com.javaentitygenerator.domain.event.EntityGeneratedEvent;
import com.javaentitygenerator.domain.service.EntityGenerator;
import com.javaentitygenerator.grpc.EntityGeneratorServiceGrpc;
import com.javaentitygenerator.grpc.FieldDefinition;
import com.javaentitygenerator.grpc.GenerateEntityRequest;
import com.javaentitygenerator.grpc.GenerateEntityResponse;
import com.javaentitygenerator.infrastructure.adapter.in.grpc.mapper.EntityGrpcMapper;

import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityGeneratorGrpcServiceTest {

    private final List<EntityGeneratedEvent> events = new ArrayList<>();
    private Server server;
    private ManagedChannel channel;
    private EntityGeneratorServiceGrpc.EntityGeneratorServiceBlockingStub stub;

    @BeforeEach
    void startServer() throws Exception {
        String name = InProcessServerBuilder.generateName();
        var useCase = new GenerateEntityService(new EntityGenerator(), events::add);

        server = InProcessServerBuilder.forName(name)
                .directExecutor()
                .addService(new EntityGeneratorGrpcService(useCase, new EntityGrpcMapper()))
                .build()
                .start();
        channel = InProcessChannelBuilder.forName(name).directExecutor().build();
        stub = EntityGeneratorServiceGrpc.newBlockingStub(channel);
    }

    @AfterEach
    void stopServer() {
        channel.shutdownNow();
        server.shutdownNow();
    }

    @Test
    void shouldGenerateEntityAndPublishEvent() {
        GenerateEntityResponse response = stub.generateEntity(
                request("Commande", "UUID", field("montant", "BigDecimal")));

        assertEquals("SUCCESS", response.getStatus());
        assertEquals("Commande", response.getEntityName());
        assertTrue(response.getGeneratedCode().contains("private BigDecimal montant;"));
        assertEquals(1, events.size());
        assertEquals("UUID", events.get(0).idType().getJavaType());
    }

    @Test
    void shouldRejectUnknownType() {
        assertInvalid(request("Commande", "Money"));
    }

    @Test
    void shouldRejectInvalidEntityName() {
        assertInvalid(request("commande", "UUID"));
    }

    @Test
    void shouldRejectDuplicateFields() {
        assertInvalid(request("Commande", "UUID",
                field("ref", "String"), field("Ref", "Long")));
    }

    @Test
    void shouldRejectEmptyRequest() {
        assertInvalid(GenerateEntityRequest.getDefaultInstance());
    }

    private void assertInvalid(GenerateEntityRequest request) {
        StatusRuntimeException error = assertThrows(
                StatusRuntimeException.class, () -> stub.generateEntity(request));

        assertEquals(Status.Code.INVALID_ARGUMENT, error.getStatus().getCode());
        assertTrue(events.isEmpty());
    }

    private static GenerateEntityRequest request(
            String name, String idType, FieldDefinition... fields) {

        return GenerateEntityRequest.newBuilder()
                .setEntityName(name)
                .setIdType(idType)
                .addAllFields(List.of(fields))
                .build();
    }

    private static FieldDefinition field(String name, String type) {
        return FieldDefinition.newBuilder().setName(name).setType(type).build();
    }
}
