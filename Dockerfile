# Multi-stage Dockerfile for BIKERENT (works on Render, Railway, Fly.io, Cloud Run, Docker)
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src src
RUN ./mvnw package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S bikerent && adduser -S bikerent -G bikerent \
    && mkdir -p /app/data && chown -R bikerent:bikerent /app

COPY --from=build /workspace/target/bikerent-1.0.0.jar /app/app.jar

USER bikerent
EXPOSE 8080
VOLUME ["/app/data"]

ENV PORT=8080 \
    JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

HEALTHCHECK --interval=30s --timeout=5s --start-period=25s --retries=3 \
  CMD wget -qO- http://localhost:${PORT}/api/health >/dev/null 2>&1 || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
