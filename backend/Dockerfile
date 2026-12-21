# Lightweight multi-stage Dockerfile for deploying Spring Boot backend to Render / Railway
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring \
    && mkdir -p /var/data/ramanujan-quiz/certificates \
    && chown -R spring:spring /var/data/ramanujan-quiz /app
COPY --from=build /app/target/ramanujan-quiz-backend-1.0.0.jar app.jar
USER spring
ENV PORT=8080 \
    SPRING_PROFILES_ACTIVE=prod \
    CERT_STORAGE_DIR=/var/data/ramanujan-quiz/certificates
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:InitialRAMPercentage=25.0", "-XX:MaxRAMPercentage=70.0", "-jar", "app.jar"]
