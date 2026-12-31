<<<<<<< HEAD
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
=======
# Java Entity Generator

Génère le code source d'une Entity Java à partir de son nom, du type de son identifiant et de ses attributs.

## Architecture

```text
 Frontend ──REST POST──► generator-service ◄──gRPC── grpc-client
    │                     :8080 REST
    │                     :9090 gRPC
    │                          │ Kafka : entity-generated
    │                          ▼
    └──────REST GET──────► history-service :8081 ──► PostgreSQL
                                   │ échecs
                                   ▼
                          entity-generated.DLT
```

| Communication | Usage | Nature |
|---|---|---|
| REST | frontend vers les deux services | synchrone |
| gRPC | grpc-client vers generator-service | synchrone |
| Kafka | generator-service vers history-service | asynchrone |

```text
proto/              contrat gRPC, partagé par le serveur et le client
contracts/          schéma JSON de l'événement Kafka
generator-service/  génération, REST, serveur gRPC, producer Kafka
history-service/    consumer Kafka, PostgreSQL, REST
grpc-client/        application Java autonome (sans contexte Spring)
frontend/           interface web statique
scripts/            vérification de bout en bout
```

Les deux services n'ont aucune dépendance de code entre eux. Chaque module a son propre `pom.xml`.

Chaque service suit l'architecture hexagonale :

- `domain` : règles métier (`EntityDefinition`, `FieldDefinition`, `FieldType`, `EntityGenerator` ; `GenerationRecord`).
- `application` : ports d'entrée et de sortie, cas d'utilisation.
- `infrastructure/adapter/in` : REST et gRPC (generator), Kafka et REST (history).
- `infrastructure/adapter/out` : outbox et Kafka (generator), JDBC (history).

REST et gRPC appellent le même `GenerateEntityUseCase` : un événement est donc publié une fois par génération réussie, quelle que soit l'entrée.

## Démarrage

Prérequis : Java 21 et Docker. Le Maven Wrapper télécharge Maven.

```bash
docker compose up -d --build        # Kafka, PostgreSQL, les deux services
```

Ou composant par composant :

```bash
docker compose up -d --wait kafka history-db
./mvnw -f generator-service/pom.xml spring-boot:run
./mvnw -f history-service/pom.xml spring-boot:run      # autre terminal
```

Sous Windows, remplacer `./mvnw` par `mvnw.cmd`. Le générateur démarre aussi seul, sans Kafka, avec
`-Dspring-boot.run.arguments=--app.kafka.enabled=false` (les générations ne sont alors pas historisées).

Frontend :

```bash
cd frontend
python -m http.server 5500          # puis http://localhost:5500
```

## API REST

| Service | Méthode et chemin | Réponse |
|---|---|---|
| generator (8080) | `POST /api/entities/generate` | code généré, ou 400 |
| generator | `GET /api/entities/field-types` | types pris en charge |
| generator | `GET /api/health` | `{"status":"UP"}` |
| history (8081) | `GET /api/history?limit=100` | générations, les plus récentes d'abord (500 maximum) |
| history | `GET /api/history/{eventId}` | détail ; 404 si inconnu, 400 si l'id n'est pas un UUID |
| history | `GET /api/health` | `{"status":"UP"}` (le processus répond ; la base n'est pas testée) |

```bash
curl -X POST http://localhost:8080/api/entities/generate \
  -H 'Content-Type: application/json' \
  -d '{"entityName":"Commande","idType":"UUID","fields":[{"name":"montant","type":"BigDecimal"}]}'

curl http://localhost:8081/api/history
```

```json
[{"eventId":"…","entityName":"Commande","idType":"UUID","generatedAt":"2026-12-30T10:00:00Z","status":"SUCCESS"}]
```

La collection `postman/` contient ces requêtes.

## gRPC

Contrat : `proto/entity_generator.proto`, service `generator.EntityGeneratorService`, méthode `GenerateEntity`.

| Message | Champs |
|---|---|
| `GenerateEntityRequest` | `entity_name`, `id_type`, `fields[] {name, type}` |
| `GenerateEntityResponse` | `entity_name`, `generated_code`, `status` |

Erreurs : `INVALID_ARGUMENT` (définition refusée), `INTERNAL` (échec de génération).
`aggregate_name` a été renommé sans changer le numéro du champ : le format binaire reste compatible,
mais le code des anciens clients et leurs requêtes JSON doivent être mis à jour.

### Client

```bash
./mvnw -f grpc-client/pom.xml package
export GRPC_SERVER_HOST=localhost GRPC_SERVER_PORT=9090   # obligatoires
export GRPC_TIMEOUT_SECONDS=5                             # facultatif
java -jar grpc-client/target/grpc-client.jar                                   # démonstration
java -jar grpc-client/target/grpc-client.jar Client Long nom:String solde:BigDecimal
```

PowerShell : `$env:GRPC_SERVER_HOST="localhost"; $env:GRPC_SERVER_PORT="9090"`.

Codes de sortie : 0 succès, 1 erreur gRPC, 2 configuration ou arguments invalides.
La connexion est en clair (`usePlaintext`) : ajouter TLS avant toute exposition réseau.

Avec grpcurl :

```bash
grpcurl -plaintext -import-path proto -proto entity_generator.proto \
  -d '{"entity_name":"Commande","id_type":"UUID","fields":[{"name":"montant","type":"BigDecimal"}]}' \
  localhost:9090 generator.EntityGeneratorService/GenerateEntity
```

## Kafka

Topic `entity-generated`, clé = `entityName`, valeur JSON (schéma : `contracts/entity-generated.schema.json`) :

```json
{"eventId":"7b0c6f2e-8a1d-4c55-9a0e-2f1d3b4c5d6e","eventType":"ENTITY_GENERATED","schemaVersion":1,
 "entityName":"Commande","idType":"UUID","status":"SUCCESS","timestamp":"2026-12-30T10:00:00Z"}
```

Le code Java généré n'est pas diffusé.

**Producer.** L'événement est d'abord écrit dans une boîte d'envoi sur disque (`data/outbox`), puis envoyé avec
`acks=all` et l'idempotence activée. Le fichier n'est supprimé qu'après l'acquittement ; sinon il est renvoyé
toutes les 5 s, y compris après un redémarrage. La génération réussit même si Kafka est arrêté.

**Consumer.** L'offset est validé après l'écriture en base. La clé primaire `event_id` rend les redélivrances sans effet.

| Échec | Traitement |
|---|---|
| JSON ou contrat invalide | Dead Letter Topic immédiatement |
| Base indisponible | nouvelle tentative toutes les 5 s, sans limite |
| Autre erreur | 3 nouvelles tentatives, puis Dead Letter Topic |

Limites : si le disque de l'outbox est inaccessible, l'événement est seulement journalisé (niveau ERROR, contenu
complet) ; un répertoire d'outbox ne doit servir qu'à une instance ; la configuration Docker a un seul broker,
donc sans réplication.

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:19092 --topic entity-generated.DLT --from-beginning
```

## Base de données

Seul `history-service` en possède une (PostgreSQL, volume `history-data`). La table `generation_history`
(`event_id` clé primaire, `entity_name`, `id_type`, `generated_at`, `status`) est créée au démarrage par `schema.sql`.
Sans Docker : créer une base et un utilisateur `history`, puis régler les variables ci-dessous.

## Variables d'environnement

| Variable | Défaut | Composant |
|---|---|---|
| `SERVER_PORT` | 8080 / 8081 | services |
| `GRPC_PORT` | 9090 | generator |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | services |
| `KAFKA_TOPIC` | `entity-generated` | services |
| `KAFKA_DEAD_LETTER_TOPIC` | `entity-generated.DLT` | history |
| `OUTBOX_DIRECTORY` | `data/outbox` | generator |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | `jdbc:postgresql://localhost:5432/history`, `history`, `history` | history |
| `GRPC_SERVER_HOST`, `GRPC_SERVER_PORT` | aucun (obligatoires) | grpc-client |
| `GRPC_TIMEOUT_SECONDS` | 5 | grpc-client |

Le frontend appelle `localhost:8080` et `localhost:8081` (constantes en tête de `script.js`).

## Compilation et tests

```bash
./mvnw verify                                   # les trois modules
./mvnw -f generator-service/pom.xml verify      # un seul module
```

Les tests utilisent un Kafka embarqué et H2 : Docker n'est pas nécessaire.

Test client contre un serveur réellement démarré (avec `GRPC_SERVER_HOST` et `GRPC_SERVER_PORT` définis) :

```bash
./mvnw -f grpc-client/pom.xml test -Dtest=RealServerIT
```

Vérification complète (REST, gRPC, doublon, DLT, panne Kafka, panne de base), sous Linux, macOS ou Git Bash :

```bash
docker compose up -d --build
./scripts/verify-e2e.sh
```

## Démonstration

1. `docker compose up -d --build`, puis lancer le frontend.
2. Générer `Commande` dans le formulaire : le code s'affiche, puis la ligne apparaît dans l'historique.
3. Lancer le client gRPC : le code s'affiche dans le terminal, `docker compose logs generator-service` montre
   la demande, et « Actualiser » affiche la nouvelle ligne.
4. `docker compose stop history-service`, générer une Entity, puis `docker compose start history-service` :
   elle apparaît dans l'historique après le redémarrage.
>>>>>>> feature/domain-core
