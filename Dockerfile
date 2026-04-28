# Stage 1 - Build
FROM gradle:8.5-jdk21 AS build

WORKDIR /app

# Copy build files
COPY --chown=gradle:gradle build.gradle.kts settings.gradle.kts gradlew* ./
COPY --chown=gradle:gradle gradle ./gradle

# Copy source code for both modules
COPY --chown=gradle:gradle ticket-app/src ./ticket-app/src
COPY --chown=gradle:gradle ticket-app/build.gradle.kts ./ticket-app/
COPY --chown=gradle:gradle payment-processor/src ./payment-processor/src
COPY --chown=gradle:gradle payment-processor/build.gradle.kts ./payment-processor/

# Build application
ARG APP_NAME=ticket-app
RUN gradle :${APP_NAME}:bootJar --no-daemon -x test || gradle :${APP_NAME}:jar --no-daemon -x test

# Stage 2 - Runtime
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Install timezone data
RUN apk add --no-cache tzdata

# Create non-root user
RUN addgroup -g 1001 appgroup && \
    adduser -u 1001 -G appgroup -s /bin/sh -D appuser

# Copy jar from build stage - use wildcard to match any jar
COPY --from=build --chown=appuser:appgroup /app/ticket-app/build/libs/*.jar app.jar

# Expose port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Run as non-root user
USER appuser

# Entry point
ENTRYPOINT ["java", "-jar", "app.jar"]
