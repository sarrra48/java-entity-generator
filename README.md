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
