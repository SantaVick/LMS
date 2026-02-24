# =============================================================================
# Stage 1: Build the application
# =============================================================================
FROM eclipse-temurin:21-jdk-alpine AS builder

# Set working directory
WORKDIR /build

# Copy Maven files first → excellent layer caching
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .

# Download dependencies (this layer caches very well)
RUN chmod +x mvnw && \
    ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the JAR – skip tests for faster CI/deploy builds
# (you should run tests locally or in CI)
RUN ./mvnw clean package -DskipTests

# =============================================================================
# Stage 2: Lightweight runtime image
# =============================================================================
FROM eclipse-temurin:21-jre-alpine

# Create non-root user → security best practice
RUN addgroup -S app && adduser -S appuser -G app

# Application directory
WORKDIR /app

# Copy only the final JAR
COPY --from=builder /build/target/*.jar app.jar

# Set correct ownership
RUN chown -R appuser:app /app

# Run as non-root user
USER appuser:app

# Expose default Spring Boot port
# Render / other PaaS platforms will forward traffic to $PORT
EXPOSE 8080

# Use $PORT env var (set by Render/Railway/Fly), fallback to 8080
ENV PORT=8080

# Start the application
# Use exec form + java options suitable for free tier (512–1024 MB limit)
ENTRYPOINT exec java \
    -XX:InitialRAMPercentage=75.0 \
    -XX:MaxRAMPercentage=75.0 \
    -XX:+UseSerialGC \
    -jar app.jar