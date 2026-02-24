# =============================================================================
# Stage 1: Build the JAR (full JDK)
# =============================================================================
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

# Copy Maven files first → maximizes cache reuse
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .

# Download dependencies (cached layer)
RUN chmod +x mvnw && \
    ./mvnw dependency:go-offline -B

# Copy source code & build
COPY src ./src

# Skip tests for faster CI/deploy builds (run them locally / in pipeline)
RUN ./mvnw clean package -DskipTests

# =============================================================================
# Stage 2: Runtime image (slim JRE only)
# =============================================================================
FROM eclipse-temurin:21-jre-alpine

# Create non-root user/group → security best practice
RUN addgroup -S appgroup && \
    adduser -S appuser -G appgroup

WORKDIR /app

# Copy only the built JAR
COPY --from=builder /build/target/*.jar app.jar

# Set ownership
RUN chown -R appuser:appgroup /app

# Run as non-root
USER appuser:appgroup

# Expose default Spring Boot port
EXPOSE 8080

# Fallback port if $PORT not set by platform (Render/Railway/Fly set it)
ENV PORT=8080

# JVM flags optimized for containers (free tier ~512–1024 MB limit)
# - Container aware + heap ~75% of container memory
# - SerialGC or G1GC (Serial is lighter for small containers)
# - Exit on OOM to restart faster
ENTRYPOINT exec java \
    -XX:+UseContainerSupport \
    -XX:InitialRAMPercentage=50.0 \
    -XX:MaxRAMPercentage=75.0 \
    -XX:+UseSerialGC \
    -XX:+ExitOnOutOfMemoryError \
    -jar app.jar