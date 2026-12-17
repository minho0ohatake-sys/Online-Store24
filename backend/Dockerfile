# =============================================================================
# Backend — Spring Boot (multi-stage)
# Build: docker compose --profile app build backend
# =============================================================================

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Cache dependency trước khi copy source
COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN groupadd -r store24 && useradd -r -g store24 store24 \
    && mkdir -p /app/uploads && chown -R store24:store24 /app

COPY --from=build --chown=store24:store24 /workspace/target/*.jar /app/app.jar

USER store24
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
