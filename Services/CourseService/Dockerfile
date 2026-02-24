# =============================================================================
# Stage 1: Build the application
# =============================================================================
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

# Copy Maven files first → excellent caching for dependencies
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .

# Download dependencies only (this layer is cached on rebuilds)
RUN chmod +x mvnw && \
    ./mvnw dependency:go-offline -B

# Copy source code and build the JAR
COPY src ./src

# Skip tests during Docker build (run them locally or in CI pipeline)
RUN ./mvnw clean package -DskipTests

# =============================================================================
# Stage 2: Runtime image (small JRE only)
# =============================================================================
FROM eclipse-temurin:21-jre-alpine

# Create non-root user → security best practice
RUN addgroup -S coursesvc && \
    adduser -S coursesvc-user -G coursesvc

WORKDIR /app

# Copy only the final JAR from builder stage
COPY --from=builder /build/target/*.jar app.jar

# Fix ownership
RUN chown -R coursesvc-user:coursesvc /app

# Run as non-root user
USER coursesvc-user:coursesvc

# Expose default Spring Boot port
EXPOSE 8080

# Render / Railway / Fly.io / Koyeb set $PORT automatically
ENV PORT=8080

# JVM flags optimized for small containers (free tier usually 512–1024 MB)
# Use SerialGC for low memory footprint
# Exit fast on OOM so container restarts quicker
ENTRYPOINT exec java \
    -XX:+UseContainerSupport \
    -XX:InitialRAMPercentage=50.0 \
    -XX:MaxRAMPercentage=75.0 \
    -XX:+UseSerialGC \
    -XX:+ExitOnOutOfMemoryError \
    -jar app.jar