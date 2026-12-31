#!/usr/bin/env bash
# Vérifie la chaîne REST/gRPC -> Kafka -> history-service -> PostgreSQL.
# Prérequis : docker compose up -d --build ; Java 21 ; curl. Lancer depuis n'importe où.
set -euo pipefail
cd "$(dirname "$0")/.."
GEN=http://localhost:8080/api
HIST=http://localhost:8081/api
suffix=$(date +%s)

fail() { echo "ECHEC : $1" >&2; exit 1; }
wait_http() { for _ in $(seq 90); do curl -fs "$1" >/dev/null 2>&1 && return 0; sleep 2; done; fail "$1 injoignable"; }
count() { curl -fs "$HIST/history?limit=500" | grep -o "\"entityName\":\"$1\"" | wc -l; }
wait_entity() { for _ in $(seq 60); do [ "$(count "$1")" -ge 1 ] && return 0; sleep 1; done; fail "$1 absent de l'historique"; }
generate() {
  curl -fs -X POST "$GEN/entities/generate" -H 'Content-Type: application/json' \
    -d "{\"entityName\":\"$1\",\"idType\":\"UUID\",\"fields\":[{\"name\":\"montant\",\"type\":\"BigDecimal\"}]}" >/dev/null
}

wait_http $GEN/health
wait_http $HIST/health

echo "1. REST -> historique"
generate "Rest$suffix"; wait_entity "Rest$suffix"

echo "2. Client gRPC -> historique"
./mvnw -q -f grpc-client/pom.xml package -DskipTests
GRPC_SERVER_HOST=localhost GRPC_SERVER_PORT=9090 \
  java -jar grpc-client/target/grpc-client.jar "Grpc$suffix" Long nom:String
wait_entity "Grpc$suffix"

echo "3. Doublon et message invalide"
kafka() { docker compose exec -T kafka /opt/kafka/bin/"$@"; }
event="{\"eventId\":\"$(cat /proc/sys/kernel/random/uuid)\",\"eventType\":\"ENTITY_GENERATED\",\"schemaVersion\":1,\"entityName\":\"Dup$suffix\",\"idType\":\"UUID\",\"status\":\"SUCCESS\",\"timestamp\":\"2026-01-01T00:00:00Z\"}"
printf '%s\n%s\ninvalide-%s\n' "$event" "$event" "$suffix" |
  kafka kafka-console-producer.sh --bootstrap-server localhost:19092 --topic entity-generated
wait_entity "Dup$suffix"; sleep 3
[ "$(count "Dup$suffix")" -eq 1 ] || fail "doublon enregistré"
kafka kafka-console-consumer.sh --bootstrap-server localhost:19092 --topic entity-generated.DLT \
  --from-beginning --timeout-ms 10000 2>/dev/null | grep -q "invalide-$suffix" || fail "message absent du DLT"

echo "4. Kafka arrêté : l'événement est conservé puis publié"
docker compose stop kafka
generate "Panne$suffix"
docker compose restart generator-service; wait_http $GEN/health
docker compose start kafka
wait_entity "Panne$suffix"

echo "5. Base arrêtée : l'événement est retraité au retour"
docker compose stop history-db
generate "Base$suffix"; sleep 8
docker compose start history-db
wait_entity "Base$suffix"

echo "Toutes les vérifications ont réussi."
