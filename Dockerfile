# ===========================
# Build stage
# ===========================
FROM gradle:8.5-jdk21-alpine AS build

WORKDIR /app

# Gradle config
COPY build.gradle settings.gradle ./
COPY gradle ./gradle

# Source
COPY src ./src

# Build application (skip tests for faster builds)
RUN gradle clean build -x test --no-daemon

# ===========================
# Runtime stage
# ===========================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Non-root user
RUN addgroup -S spring && adduser -S spring -G spring

# JAR
COPY --from=build /app/build/libs/*.jar app.jar

# Permissions
RUN chown -R spring:spring /app
USER spring

# App port
EXPOSE 8081

# Healthcheck for Docker
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8081/actuator/health || exit 1

# Run app
ENTRYPOINT ["java", "-jar", "app.jar"]
