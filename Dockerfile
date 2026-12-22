# Build stage
# The old `maven:3.8-openjdk-8-slim` base is EOL (2022, Debian buster, JDK 8u342).
# Use the currently maintained Maven image built on Eclipse Temurin 8.
FROM maven:3.9-eclipse-temurin-8 AS builder

WORKDIR /build

# Copy pom files first for better layer caching
COPY pom.xml .
COPY assignment-admin/pom.xml assignment-admin/
COPY assignment-framework/pom.xml assignment-framework/
COPY assignment-system/pom.xml assignment-system/
COPY assignment-common/pom.xml assignment-common/
COPY assignment-business/pom.xml assignment-business/

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B

# Copy source code
COPY assignment-admin/src assignment-admin/src
COPY assignment-framework/src assignment-framework/src
COPY assignment-system/src assignment-system/src
COPY assignment-common/src assignment-common/src
COPY assignment-business/src assignment-business/src

# Build the project
RUN mvn clean package -DskipTests -B

# Runtime stage
# `openjdk:8-jre-slim` no longer exists on Docker Hub (all `openjdk` tags were
# removed); `eclipse-temurin:8-jre-*` is the supported replacement.
# jammy (glibc) is used instead of alpine so glibc-only native libs keep working.
FROM eclipse-temurin:8-jre-jammy

WORKDIR /app

# Create non-root user for security
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# Copy the built jar from builder stage
COPY --from=builder /build/assignment-admin/target/assignment-admin.jar app.jar

# Create the directories the app writes to. logback.xml hardcodes
# `log.path=/home/assignment/logs`, and a missing directory makes Spring Boot
# abort with "Logback configuration error detected", so it must exist and be
# writable by appuser.
RUN mkdir -p /home/assignment/logs /home/assignment/uploadPath \
    && chown -R appuser:appgroup /home/assignment /app

# Switch to non-root user
USER appuser

# server.port is ${SERVER_PORT:8848} in application-dev.yml; the container listens
# on 8080 so it matches the port published by the deploy workflow.
ENV SERVER_PORT=8080

# assignment.profile defaults to the Windows path D:/assignment/uploadPath;
# point it at the writable directory created above.
ENV ASSIGNMENT_PROFILE=/home/assignment/uploadPath

# Expose the application port
EXPOSE 8080

# JVM options for container environment
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

# Exec form via sh so $JAVA_OPTS is expanded; exec keeps java as PID 1 for signals.
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
