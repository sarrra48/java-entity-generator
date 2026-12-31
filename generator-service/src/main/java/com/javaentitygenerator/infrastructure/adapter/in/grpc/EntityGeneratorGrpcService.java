package com.javaentitygenerator.infrastructure.adapter.in.grpc;

import com.javaentitygenerator.application.port.in.GenerateEntityUseCase;
import com.javaentitygenerator.domain.model.EntityDefinition;
import com.javaentitygenerator.grpc.EntityGeneratorServiceGrpc;
import com.javaentitygenerator.grpc.GenerateEntityRequest;
import com.javaentitygenerator.grpc.GenerateEntityResponse;
import com.javaentitygenerator.infrastructure.adapter.in.grpc.mapper.EntityGrpcMapper;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import org.springframework.stereotype.Component;

/** Spring gRPC expose automatiquement tout bean implémentant BindableService. */
@Component
public class EntityGeneratorGrpcService
        extends EntityGeneratorServiceGrpc.EntityGeneratorServiceImplBase {

    private static final System.Logger log =
            System.getLogger(EntityGeneratorGrpcService.class.getName());

    private final GenerateEntityUseCase generateEntityUseCase;
    private final EntityGrpcMapper mapper;

    public EntityGeneratorGrpcService(
            GenerateEntityUseCase generateEntityUseCase,
            EntityGrpcMapper mapper) {

        this.generateEntityUseCase = generateEntityUseCase;
        this.mapper = mapper;
    }

    @Override
    public void generateEntity(
            GenerateEntityRequest request,
            StreamObserver<GenerateEntityResponse> responseObserver) {

        EntityDefinition entity;
        try {
            entity = mapper.toDomain(request);
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        }

        GenerateEntityResponse response;
        try {
            String generatedCode = generateEntityUseCase.generateEntity(entity);
            response = mapper.toResponse(entity.getName(), generatedCode);
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.ERROR, "Échec de génération de " + entity.getName(), e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Erreur interne pendant la génération")
                    .asRuntimeException());
            return;
        }

        log.log(System.Logger.Level.INFO, "gRPC : Entity {0} générée", entity.getName());
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
