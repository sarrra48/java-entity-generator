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


RMQ:

So where is Kafka?
Later, **colleague** 3 will implement an adapter, something like:

KafkaEntityGeneratedEventPublisher.java
@Component
public class KafkaEntityGeneratedEventPublisher
        implements EntityGeneratedEventPublisher {

    // Kafka implementation goes here

}

This class will implement the interface and use Kafka to publish the event.

The application service won't need to change.

This separation allows communication technologies to be added or replaced without modifying the core business logic.
