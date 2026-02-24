# =============================================================================
# Stage 1: Build the application
# =============================================================================
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

# Copy Maven files first → best caching
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .

# Download dependencies only (cached layer)
RUN chmod +x mvnw && \
    ./mvnw dependency:go-offline -B

# Copy source & build
COPY src ./src

# Skip tests during image build (run them locally / CI)
RUN ./mvnw clean package -DskipTests

# =============================================================================
# Stage 2: Runtime image (small JRE)
# =============================================================================
FROM eclipse-temurin:21-jre-alpine

# Security: non-root user
RUN addgroup -S discussion && \
    adduser -S discussion-user -G discussion

WORKDIR /app

# Copy only the final JAR
COPY --from=builder /build/target/*.jar app.jar

# Fix permissions
RUN chown -R discussion-user:discussion /app

USER discussion-user:discussion

# Default Spring Boot port
EXPOSE 8080

# Render / Railway / Fly.io set $PORT → fallback to 8080
ENV PORT=8080

# JVM flags suitable for free-tier containers
# - Container-aware heap
# - Conservative GC for low memory
# - Exit fast on OOM (container restarts quicker)
ENTRYPOINT exec java \
    -XX:+UseContainerSupport \
    -XX:InitialRAMPercentage=50.0 \
    -XX:MaxRAMPercentage=75.0 \
    -XX:+UseSerialGC \
    -XX:+ExitOnOutOfMemoryError \
    -jar app.jar