# Multi-stage build for Spring Boot (Java 21)

FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy build files first to leverage layer caching
COPY pom.xml ./
COPY .mvn/ .mvn/
COPY mvnw mvnw
RUN chmod +x mvnw && ./mvnw -q -DskipTests dependency:go-offline

# Copy sources and build
COPY src/ src/
COPY src/main/resources/application.properties src/main/resources/application.properties
RUN ./mvnw -q -DskipTests package


FROM eclipse-temurin:21-jre-alpine AS runner
ENV APP_HOME=/opt/app \
    JAVA_OPTS="-Djava.net.preferIPv4Stack=true -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0"
WORKDIR ${APP_HOME}

# Ensure CA certificates for TLS (Supabase requires SSL)
RUN apk add --no-cache ca-certificates && update-ca-certificates

# Optional: copy .env if you want it baked into the image (you can also mount it)
COPY --chown=0:0 .env ${APP_HOME}/.env

COPY --from=builder /app/target/*.jar ${APP_HOME}/app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=20s CMD wget -qO- http://localhost:8080/hello || exit 1

ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]


