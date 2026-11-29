# Multi-stage build tuned for low-memory PaaS containers (e.g. 512 MB RAM free tiers)
FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder
WORKDIR /build

COPY pom.xml .
RUN mvn -B -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S pathpilot && adduser -S pathpilot -G pathpilot
WORKDIR /app

RUN mkdir -p /app/uploads && chown -R pathpilot:pathpilot /app
COPY --from=builder /build/target/*.jar /app/app.jar

USER pathpilot
EXPOSE 8080

# Cap JVM heap inside 512 MB containers to leave room for metaspace and native memory.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70.0 -XX:+UseSerialGC -Djava.security.egd=file:/dev/urandom"

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- "http://127.0.0.1:${PORT:-8080}/api/health" >/dev/null || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
