# Java Entity Generator

## Project Overview

Java Entity Generator is a tool designed to automatically generate Java class source code from user-defined entity specifications.

## Team Work Distribution

| Member | Responsibilities | 
|---|---|
| Collègue 1 | DDD Architecture + Domain + Entity Generator + Application Layer |
| Collègue 2 | REST API + Frontend Integration |
| Collègue 3 | gRPC + Kafka Integration |

## GitHub Organization

A single repository with three feature branches:

```text
main
 ├── feature/domain-core
 ├── feature/rest-api
 └── feature/grpc-kafka
```

## Main DDD Concepts

1. **Aggregate Root Definition:** Represents the entity specification being generated. It contains the entity name, identifier type, and its attributes.

2. **Field Definition:** Represents an individual attribute, including its name and Java type.

3. **Field Type:** Defines the supported Java data types.

4. **Entity Generator:** Implements the domain logic responsible for transforming an entity definition into Java source code.

## Hexagonal Architecture (Ports and Adapters)

Hexagonal Architecture separates the application's business logic from external technologies. It organizes the application around ports (interfaces) and adapters (implementations).

The architecture is divided into three main layers:

- **Domain Layer:** Contains the core business concepts, validation rules, and code-generation logic.

- **Application Layer:** Coordinates the execution of business use cases. It defines the application's input and output ports and connects the domain logic to external systems through abstractions.

- **Infrastructure Layer:** Contains the technical implementations of the ports, including REST controllers, gRPC services, and Kafka producers or consumers.


## Event Publishing

The application uses an output port called `EntityGeneratedEventPublisher` to publish an event whenever a Java entity is generated.

This abstraction allows the application layer to remain independent of the messaging technology.

Currently, a temporary logging adapter (`LoggingEntityGeneratedEventPublisher`) implements this port.

In the next integration phase, this adapter will be replaced or complemented by a Kafka-based implementation developed by Colleague 3.

The application service will not need to change because it depends on the output port rather than a specific messaging technology.

## Current Implementation Status

The following components have been implemented:

- Domain models and validation.
- Supported Java field types.
- Java source code generation.
- Constructors, getters and setters generation.
- Required Java import generation.
- Application input and output ports.
- Entity generation application service.
- Domain event for entity generation.
- Spring application configuration.
- Temporary logging event publisher.
- Unit tests for domain and application components.

## Future Integration



The project will be extended with three communication components:

REST API — Colleague 2: Provides HTTP endpoints that allow the frontend to send entity definitions and receive the generated Java code.

Frontend connection — Colleague 2: Connects supposed ready the web interface to the backend, allowing users to define entities, submit their specifications, and view or copy the generated Java code.

gRPC — Colleague 3: Provides a way for other applications or services to communicate with our application through remote procedure calls (RPC).

Kafka — Colleague 3: Handles asynchronous event communication. When an entity is generated, an event can be published to Kafka so other services can process it without interrupting the generation process.
