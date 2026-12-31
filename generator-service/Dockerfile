# Contexte de construction : la racine du projet
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY proto proto
COPY generator-service/pom.xml generator-service/pom.xml
COPY generator-service/src generator-service/src
RUN mvn -B -f generator-service/pom.xml package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/generator-service/target/generator-service.jar app.jar
EXPOSE 8080 9090
ENTRYPOINT ["java", "-jar", "app.jar"]
