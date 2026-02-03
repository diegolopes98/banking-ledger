FROM eclipse-temurin:25-jdk-jammy AS builder

WORKDIR /workspace

COPY gradlew .
COPY gradle gradle/
COPY build.gradle .
COPY settings.gradle .
COPY domain domain/
COPY application application/
COPY infrastructure infrastructure/

RUN chmod +x ./gradlew && \
    ./gradlew :infrastructure:build -x test --no-daemon

FROM eclipse-temurin:25.0.1_8-jre-alpine-3.23@sha256:fa349bc80dc209c9e98e61e2cc5c7d09d00d9e1abc23a5caec8a0ae78d49a4a1

WORKDIR /app

RUN addgroup -S app && adduser -D -h /app -s /usr/sbin/nologin -S -G app app && chown -R app:app /app

COPY --from=builder /workspace/infrastructure/build/libs/*.jar app.jar

RUN chown app:app app.jar

USER app

ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
