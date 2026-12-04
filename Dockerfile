# syntax=docker/dockerfile:1
# Un solo Dockerfile para todo: Vercel (Container runtime), Render, Railway, Fly.io, Cloud Run o tu servidor.

# ---------- 1) Compilar ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Primero solo los archivos de Gradle: así las dependencias quedan en caché entre builds.
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew --no-daemon --console=plain dependencies > /dev/null || true

COPY src src
RUN ./gradlew --no-daemon --console=plain bootJar -x test

# ---------- 2) Ejecutar ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/build/libs/app.jar app.jar

# Vercel enruta al puerto 80 por defecto. Otras plataformas inyectan su propio PORT y lo sobrescriben.
ENV PORT=80 \
    SPRING_PROFILES_ACTIVE=prod \
    APP_TIMEZONE=America/Bogota \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Djava.security.egd=file:/dev/urandom"
EXPOSE 80

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
