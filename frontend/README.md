# API REST et frontend (personne 2)

## Lancer

Depuis la racine du projet (Java 21) :

    ./mvnw spring-boot:run          (Windows : mvnw.cmd spring-boot:run)

Puis, dans un second terminal :

    cd frontend
    python -m http.server 5500

et ouvrir http://localhost:5500

## API

| Méthode | Endpoint | Réponse |
|---|---|---|
| POST | /api/entities/generate | code généré (200) ou erreur (400) |
| GET | /api/entities/field-types | liste des types |
| GET | /api/health | {"status":"UP"} |

Requête :

    {"aggregateName":"Commande","idType":"UUID",
     "fields":[{"name":"montant","type":"BigDecimal"}]}

Erreur :

    {"status":"ERROR","message":"Duplicate field: montant"}

## Tests

    ./mvnw test

La collection `postman/entity-generator.postman_collection.json` s'importe dans Postman.
