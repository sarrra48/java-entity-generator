# Contexte de construction : la racine du projet
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY history-service/pom.xml history-service/pom.xml
COPY history-service/src history-service/src
RUN mvn -B -f history-service/pom.xml package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/history-service/target/history-service.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
