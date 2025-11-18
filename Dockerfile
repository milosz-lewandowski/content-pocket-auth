# ---- Step 1: Build stage ----
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

# Copy Gradle build files first to leverage caching
COPY build.gradle.kts settings.gradle.kts gradlew gradlew.bat ./
COPY gradle ./gradle

# Copy all source code
COPY . .

# Build the Spring Boot JAR
RUN ./gradlew clean bootJar -x test

# ---- Step 2: Runtime stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy built jar from builder image
COPY --from=builder /app/build/libs/*.jar app.jar

# Expose port
EXPOSE 8080

# Default run command
ENTRYPOINT ["java", "-jar", "app.jar"]
