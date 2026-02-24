# =============================================================================
# Stage 1: Build the JAR
# =============================================================================
FROM eclipse-temurin:21-jdk-alpine AS builder

# Working directory for build
WORKDIR /build

# Copy Maven wrapper and pom first → excellent caching
COPY .mvn/ .mvn/
COPY mvnw .
COPY pom.xml .

# Download dependencies (this layer caches well)
RUN chmod +x mvnw && \
    ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Package the application (skip tests for faster CI/deploy builds)
RUN ./mvnw clean package -DskipTests


FROM eclipse-temurin:21-jre-alpine

# Add non-root user → security best practice
RUN addgroup -S eureka && adduser -S eureka -G eureka

# App directory
WORKDIR /app

# Copy only the final JAR
COPY --from=builder /build/target/*.jar app.jar

# Set ownership
RUN chown -R eureka:eureka /app

# Run as non-root
USER eureka:eureka

# Eureka Server standard port (clients usually look for 8761)
# But support $PORT for cloud platforms (Render sets it automatically)
EXPOSE 8761

# Fallback to 8761 if PORT not set
ENV PORT=8761

# Start the app
ENTRYPOINT exec java -jar app.jar