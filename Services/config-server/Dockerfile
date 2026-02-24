# =============================================================================
# Stage 1: Build the application
# =============================================================================
FROM eclipse-temurin:21-jdk-alpine AS builder

# Set working directory
WORKDIR /build

# Copy Maven files first → better layer caching
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .

# Download dependencies (cache this layer)
RUN chmod +x mvnw && \
    ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the JAR (skip tests to make build faster on CI/deploy)
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine

# Create non-root user for better security (recommended on Render/Fly/etc.)
RUN addgroup -S spring && adduser -S spring -G spring

# Set working directory
WORKDIR /app

# Copy only the built JAR from builder stage
COPY --from=builder /build/target/*.jar app.jar

# Change ownership to non-root user
RUN chown -R spring:spring /app

# Switch to non-root user
USER spring:spring

# Expose the port (Config Server usually runs on 8888, but Render uses $PORT)
EXPOSE 8888

# Use $PORT environment variable (Render, Railway, Fly, etc. set this automatically)
ENV PORT=8888

# Run the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]