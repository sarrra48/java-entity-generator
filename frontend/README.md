# Frontend

Démarrer `generator-service` (port 8080) et `history-service` (port 8081), puis :

    cd frontend
    python -m http.server 5500

et ouvrir http://localhost:5500

Le formulaire génère le code via `generator-service`. La section « Historique des Entities générées »
lit `history-service` : au chargement, après chaque génération (l'enregistrement passe par Kafka, avec un
léger délai) et avec le bouton « Actualiser ».

Voir le [README principal](../README.md) pour les API et le lancement.
