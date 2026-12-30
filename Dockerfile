# ============================================================
# Multi-stage Dockerfile for deploying Cryptocurrency Tracker
# Keeps backend/ and frontend/ cleanly separated in GitHub,
# and bundles frontend/ inside the final JAR for a single live URL.
# ============================================================

# Stage 1: Build Spring Boot JAR with Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy Maven config and backend source
COPY backend/pom.xml ./pom.xml
COPY backend/src ./src

# Copy separate frontend files into Spring Boot static folder (build-time only)
COPY frontend/ ./src/main/resources/static/

# Package executable JAR (skip tests for faster cloud build)
RUN mvn clean package -DskipTests

# Stage 2: Run lightweight Java runtime
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
