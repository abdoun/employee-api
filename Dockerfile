# syntax=docker/dockerfile:1

# ---------- build stage ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Copy dependency descriptor first so Maven's cache layer is reused
COPY pom.xml ./
RUN mvn -B dependency:go-offline || true

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- runtime stage ----------
FROM eclipse-temurin:21-jre-jammy

RUN groupadd --system app \
    && useradd --system --uid 10001 --gid app app

WORKDIR /app
COPY --from=build /workspace/target/employee-api-0.0.1-SNAPSHOT.jar /app/employee-api.jar
RUN chown -R app:app /app

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/employee-api.jar"]
