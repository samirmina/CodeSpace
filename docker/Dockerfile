# ============================================================================
# Build stage — compile the Spring Boot web app inside Docker
# ============================================================================
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy only the POM first to leverage Docker layer caching
COPY pom.xml .

# Download dependencies (cached layer if pom.xml unchanged)
RUN mvn -B dependency:go-offline -DskipTests

# Copy the full source and build
COPY src ./src
RUN mvn -B package -DskipTests

# ============================================================================
# Runtime stage — run the Spring Boot web application
# ============================================================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# curl for the healthcheck
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Copy the built JAR from the builder stage
COPY --from=builder /build/target/chronos-1.0.0-SNAPSHOT.jar /app/chronos.jar

# Run as non-root user
RUN groupadd -r chronos && useradd -r -g chronos chronos
USER chronos

# Healthcheck: app must answer on the actuator health endpoint
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD curl -fsS http://127.0.0.1:8080/actuator/health || exit 1

# Run the Spring Boot web application
ENTRYPOINT ["java", "-jar", "/app/chronos.jar"]