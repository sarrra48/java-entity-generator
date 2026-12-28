# Java Entity Generator

A Java source-code generator that creates Java classes from user-defined entity specifications. The project follows **Domain-Driven Design (DDD)** and **Hexagonal Architecture**, and exposes the same generation use case through a web interface, a REST API, and a gRPC service. It also publishes generation events to Kafka.

## Overview

Users define an aggregate root by providing:
- The aggregate name.
- The identifier type.
- A list of fields, each with a name and Java type.

The application validates the definition and generates a Java class containing:
- The `id` attribute and the requested fields.
- Required imports.
- A constructor.
- Getters and setters.

The generated Java source code is returned to the caller. A generation event is also published through the application's event-publisher port.

## Main features

- **DDD domain model:** aggregate root definitions, field definitions, and supported field types.
- **Java code generation:** creates fields, imports, constructors, getters, and setters.
- **REST API:** accepts JSON requests and returns generated Java code.
- **Web frontend:** lets users define an aggregate, add or remove fields, generate code, and copy the result.
- **gRPC API:** exposes the same generation use case through Protocol Buffers.
- **Kafka integration:** publishes `ENTITY_GENERATED` events and consumes them for a small in-memory history.
- **Validation and tests:** checks invalid names, unsupported types, duplicate fields, and API behavior.

## Architecture

The project uses Hexagonal Architecture to keep business logic independent of communication technologies.

```text
                         +----------------------+
                         |      Frontend        |
                         |  HTML / CSS / JS     |
                         +----------+-----------+
                                    |
                                    | HTTP / JSON
                                    v
+----------------+       +----------------------+       +----------------------+
|   gRPC Client  | ----> |  Infrastructure      |       |                      |
|                |       |  Inbound Adapters    |       |                      |
+----------------+       |  REST + gRPC         |       |                      |
                         +----------+-----------+       |                      |
                                    |                   |                      |
                                    v                   |                      |
                         +----------------------+       |                      |
                         |   Application Layer  |       |                      |
                         | GenerateEntityUseCase|       |                      |
                         +----------+-----------+       |                      |
                                    |                   |                      |
                                    v                   |                      |
                         +----------------------+       |                      |
                         |     Domain Layer     |       |                      |
                         | Validation + Code    |       |                      |
                         | Generation           |       |                      |
                         +----------------------+       |                      |
                                    |                   |                      |
                                    v                   |                      |
                         +----------------------+       |                      |
                         | Output Port          | ----> | Kafka Adapter        |
                         | EntityGeneratedEvent |       | Producer / Consumer  |
                         | Publisher            |       +----------+-----------+
                         +----------------------+                  |
                                                                   v
                                                            +-------------+
                                                            |    Kafka    |
                                                            +-------------+
```

### Layers

- **Domain:** contains `AggregateRootDefinition`, `FieldDefinition`, `FieldType`, and `EntityGenerator`. It owns the business validation rules and code-generation logic.
- **Application:** contains the `GenerateEntityUseCase`, its implementation (`GenerateEntityService`), and the `EntityGeneratedEventPublisher` output port.
- **Infrastructure:** implements the external adapters: REST controllers, the gRPC service, and Kafka event publishing/consuming.
- **Frontend:** a lightweight HTML/CSS/JavaScript interface that calls the REST API.

REST and gRPC both call the same application use case. The domain does not depend on Spring Boot, REST, gRPC, or Kafka.

## Technologies

- Java 21
- Spring Boot
- Maven
- REST / HTTP and JSON
- gRPC and Protocol Buffers
- Apache Kafka
- Docker Compose
- HTML, CSS, and JavaScript

## Project structure

```text
java-entity-generator/
├── frontend/                         # Browser-based user interface
├── postman/                          # Postman collection for REST API
├── src/
│   ├── main/
│   │   ├── java/com/javaentitygenerator/
│   │   │   ├── domain/                # Domain model and generator
│   │   │   ├── application/           # Use case, ports, and service
│   │   │   └── infrastructure/
│   │   │       ├── adapter/in/rest/   # REST controllers and DTOs
│   │   │       ├── adapter/in/grpc/   # gRPC service and mapper
│   │   │       └── adapter/out/kafka/ # Kafka publisher and consumer
│   │   ├── proto/                     # Protocol Buffers definition
│   │   └── resources/                 # Application configuration
│   └── test/                          # Unit and integration tests
├── docker-compose.yml                 # Local Kafka broker
└── pom.xml
```

## Prerequisites

Install or have the following available:

- **JDK 21** (not just a JRE).
- **Maven**.
- **Docker Engine** and the Docker Compose plugin.
- **Python 3** (only to serve the static frontend).
- **grpcurl** (optional, only for testing gRPC from the terminal).

Check Java and Maven:

```bash
java -version
mvn -version
```

The project targets Java 21.

> **Maven wrapper note:** the repository contains `mvnw` and `mvnw.cmd`, but the Maven Wrapper configuration file under `.mvn/wrapper/` is not present in this project copy. Use an installed Maven (`mvn`) for the commands below until the wrapper configuration is restored.

## Run the whole project

Run the following steps in order. The commands below assume Linux/macOS and that you are in the project root directory.

### 1. Build and test the backend

```bash
mvn clean verify
```

This compiles the application and runs the test suite, including the Kafka integration test using an embedded Kafka broker.

### 2. Start Kafka

The application has Kafka integration enabled by default, so start the broker before starting the backend.

```bash
docker compose up -d kafka
```

Check that the container is running:

```bash
docker compose ps
```

The broker is exposed on `localhost:9092`. The application creates the `entity-generated` topic through its Kafka topic configuration.

### 3. Start the Spring Boot backend

Open a terminal at the project root and run:

```bash
mvn spring-boot:run
```

The backend provides:

| Service | Address |
|---|---|
| REST API | `http://localhost:8080` |
| Health check | `http://localhost:8080/api/health` |
| gRPC | `localhost:9090` |
| Kafka broker | `localhost:9092` |

Keep this terminal open while using the application.

### 4. Start the frontend

Open a **second terminal** at the project root:

```bash
python3 -m http.server 5500 --directory frontend
```

Open the following address in your browser:

```text
http://localhost:5500
```

The frontend checks the backend health endpoint and loads the supported field types. You can then enter an aggregate name, choose an ID type, add fields, generate the Java code, and copy the result.

### 5. Stop the project

- Stop the frontend and backend with `Ctrl+C` in their respective terminals.
- Stop Kafka from the project root:

```bash
docker compose down
```

This stops and removes the Kafka container created by Compose. It does not remove unrelated Docker containers or images.

## Run without Kafka

Kafka can be disabled when you only want to use the REST API, frontend, or gRPC service.

Start the backend with:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--app.kafka.enabled=false
```

The application then uses the logging event publisher instead of the Kafka publisher. You do not need to start Docker Kafka in this mode.

## REST API

Base URL:

```text
http://localhost:8080
```

### Available endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/health` | Checks whether the backend is running. |
| `GET` | `/api/entities/field-types` | Returns the supported Java field types. |
| `POST` | `/api/entities/generate` | Validates an entity definition and generates Java source code. |

### Supported field types

The domain supports:

| API value | Generated Java type |
|---|---|
| `String` | `String` |
| `Integer` | `Integer` |
| `Long` | `Long` |
| `Double` | `Double` |
| `Boolean` | `Boolean` |
| `BigDecimal` | `BigDecimal` |
| `LocalDate` | `LocalDate` |
| `LocalDateTime` | `LocalDateTime` |
| `UUID` | `UUID` |

### Generate an entity

Example request:

```bash
curl -X POST http://localhost:8080/api/entities/generate \
  -H "Content-Type: application/json" \
  -d '{
    "aggregateName": "Commande",
    "idType": "UUID",
    "fields": [
      {
        "name": "reference",
        "type": "String"
      },
      {
        "name": "montant",
        "type": "BigDecimal"
      },
      {
        "name": "dateCreation",
        "type": "LocalDate"
      }
    ]
  }'
```

A successful response has this structure:

```json
{
  "aggregateName": "Commande",
  "language": "Java",
  "generatedCode": "... generated Java source code ...",
  "status": "SUCCESS"
}
```

Invalid requests return HTTP `400` with an error response:

```json
{
  "status": "ERROR",
  "message": "..."
}
```

Examples of invalid definitions include an invalid aggregate name, an unsupported field type, a duplicate field name, or using `id` as an additional field name.

### Test the health endpoint

```bash
curl http://localhost:8080/api/health
```

Expected response:

```json
{"status":"UP"}
```

### Test with Postman

Import the collection:

```text
postman/entity-generator.postman_collection.json
```

Then send the requests to the local backend at `http://localhost:8080`.

## gRPC

The gRPC service listens on port `9090`. Its Protocol Buffers contract is:

```text
src/main/proto/entity_generator.proto
```

If `grpcurl` is installed, test the generation method from the project root:

```bash
grpcurl -plaintext \
  -import-path src/main/proto \
  -proto entity_generator.proto \
  -d '{
    "aggregate_name": "Commande",
    "id_type": "UUID",
    "fields": [
      {
        "name": "montant",
        "type": "BigDecimal"
      }
    ]
  }' \
  localhost:9090 \
  generator.EntityGeneratorService/GenerateEntity
```

The response contains the aggregate name, generated Java source code, and a status.

You can also use Postman's gRPC request feature by importing `src/main/proto/entity_generator.proto` and connecting to:

```text
localhost:9090
```

## Kafka events

When an entity is generated while Kafka is enabled, the application publishes an event to:

```text
entity-generated
```

The Kafka message contains:
- `eventId`
- `eventType`
- `aggregateName`
- `idType`
- `timestamp`

The generated source code itself is not included in the Kafka message.

To inspect events from the Kafka container:

```bash
docker exec -it entity-generator-kafka \
  /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic entity-generated \
  --from-beginning
```

The application also has a Kafka consumer that logs received events and keeps the latest 100 messages in an in-memory history. This history is lost when the application restarts.

If Kafka is unavailable, the publisher logs the failure rather than failing the code-generation operation. In that case, the event may not be delivered.

## Tests

Run the complete test suite:

```bash
mvn test
```

Or clean, compile, and verify the project:

```bash
mvn clean verify
```

The tests cover:
- Domain validation and supported field definitions.
- Generated Java fields, imports, constructors, getters, and setters.
- Application service behavior and event publishing.
- REST endpoints, validation, and error responses.
- gRPC request handling and validation.
- Kafka event publishing and consumption.

## Configuration

The main configuration is in:

```text
src/main/resources/application.properties
```

Important settings:

| Property | Default | Purpose |
|---|---|---|
| `spring.grpc.server.port` | `9090` | gRPC server port |
| `app.kafka.enabled` | `true` | Enables or disables Kafka integration |
| `app.kafka.topic` | `entity-generated` | Kafka topic name |
| `spring.kafka.bootstrap-servers` | `localhost:9092` | Kafka broker address |
| `spring.kafka.consumer.group-id` | `entity-generator-history` | Consumer group |

The Kafka bootstrap address can also be overridden with the `KAFKA_BOOTSTRAP_SERVERS` environment variable.

---

## Notes

- The frontend is a static application; it does not need a separate Node.js installation or build step.
- Start the backend before opening the frontend so that its initial health check and field-type request can succeed.
- The normal full-project startup uses Docker only for Kafka. The Spring Boot backend and frontend run directly on the host.
- The generated class is returned as source code; this application does not compile or persist the generated class.