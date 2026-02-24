# =============================================================================
# Stage 1: Build the application (full JDK)
# =============================================================================
FROM eclipse-temurin:21-jdk-alpine AS builder

# Set working directory
WORKDIR /build

# Copy Maven files first for excellent layer caching
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .

# Download dependencies (cached layer)
RUN chmod +x mvnw && \
    ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build JAR → skip tests for faster deploys (run them locally/CI)
RUN ./mvnw clean package -DskipTests

# =============================================================================
# Stage 2: Small runtime image (JRE only)
# =============================================================================
FROM eclipse-temurin:21-jre-alpine

# Create non-root user/group → security best practice (Render recommends this)
RUN addgroup -S appgroup && \
    adduser -S appuser -G appgroup

# Working directory
WORKDIR /app

# Copy only the built JAR from builder stage
COPY --from=builder /build/target/*.jar app.jar

# Set ownership to non-root user
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser:appgroup

# Expose default Spring Boot port (most web apps use 8080)
# Render / other platforms override via $PORT env var
EXPOSE 8080

# Use $PORT if provided (Render sets this automatically), fallback to 8080
ENV PORT=8080

# Run the app (use exec form for proper signal handling)
ENTRYPOINT exec java -jar app.jar