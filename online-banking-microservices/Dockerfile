FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

COPY gradle/wrapper/gradle-wrapper.properties gradle/wrapper/
COPY build.gradle settings.gradle ./

RUN mkdir -p gradle/wrapper && \
    wget -q https://services.gradle.org/distributions/gradle-8.7-bin.zip -O gradle.zip && \
    unzip -q gradle.zip && \
    ./gradle-8.7/bin/gradle dependencies --no-daemon || true

COPY src ./src

RUN ./gradle-8.7/bin/gradle bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

COPY --from=builder /app/build/libs/*.jar app.jar

RUN chown -R appuser:appgroup /app

USER appuser

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget -q --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
