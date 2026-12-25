# gRPC et Kafka (personne 3)

## Lancer

    docker compose up -d
    ./mvnw spring-boot:run          (Windows : mvnw.cmd spring-boot:run)

REST : port 8080, gRPC : port 9090, Kafka : port 9092.

Sans Docker : `./mvnw spring-boot:run -Dspring-boot.run.arguments=--app.kafka.enabled=false`

## Tester gRPC (grpcurl, depuis la racine du projet)

    grpcurl -plaintext -import-path src/main/proto -proto entity_generator.proto \
      -d '{"aggregate_name":"Commande","id_type":"UUID","fields":[{"name":"montant","type":"BigDecimal"}]}' \
      localhost:9090 generator.EntityGeneratorService/GenerateEntity

Postman fonctionne aussi : « New > gRPC », importer le fichier .proto, URL localhost:9090.

## Voir les messages Kafka

    docker exec -it entity-generator-kafka /opt/kafka/bin/kafka-console-consumer.sh \
      --bootstrap-server localhost:9092 --topic entity-generated --from-beginning

Le consumer de l'application affiche aussi chaque événement dans ses logs.

Si Kafka est arrêté, la génération réussit quand même (après 2 s au plus) et l'erreur est journalisée ;
l'événement peut alors être perdu.

## IntelliJ

Les classes gRPC sont générées dans `target/generated-sources` : lancer `./mvnw compile`
puis recharger le projet Maven si elles apparaissent en rouge.
