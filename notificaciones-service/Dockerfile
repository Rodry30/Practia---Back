FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B -pl notificaciones-service -am package -DskipTests
FROM eclipse-temurin:21-jre-jammy
RUN groupadd --gid 10001 practia && useradd --uid 10001 --gid practia --create-home practia && mkdir -p /app/keys /app/archivos && chown -R practia:practia /app
WORKDIR /app
COPY --from=build --chown=practia:practia /workspace/notificaciones-service/target/notificaciones-service-0.1.0-SNAPSHOT.jar app.jar
USER practia
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
