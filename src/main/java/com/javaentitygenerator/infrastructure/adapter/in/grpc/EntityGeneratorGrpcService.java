package com.javaentitygenerator.infrastructure.adapter.in.grpc;

import com.javaentitygenerator.application.port.in.GenerateEntityUseCase;
import com.javaentitygenerator.domain.model.AggregateRootDefinition;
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

        AggregateRootDefinition aggregate;
        try {
            aggregate = mapper.toDomain(request);
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        }

        String generatedCode = generateEntityUseCase.generateEntity(aggregate);

        responseObserver.onNext(
                mapper.toResponse(aggregate.getName(), generatedCode));
        responseObserver.onCompleted();
    }
}
