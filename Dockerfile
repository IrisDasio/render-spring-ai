# Stage 1: Build the executable Spring Boot JAR
FROM gradle:9.2.1-jdk21-alpine AS build

WORKDIR /workspace

# Copy build configuration first to improve Docker layer caching.
COPY build.gradle settings.gradle ./
RUN gradle --no-daemon dependencies

# Build the application.
COPY src ./src
RUN gradle --no-daemon clean bootJar -x test

# Stage 2: Run with a lightweight JRE image
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

# Run as a non-root user.
RUN addgroup -S spring && adduser -S spring -G spring
USER spring

COPY --from=build --chown=spring:spring /workspace/build/libs/*.jar app.jar

# Render provides PORT at runtime. Spring uses 8080 locally by default.
ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
