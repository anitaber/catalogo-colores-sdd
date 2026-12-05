# syntax=docker/dockerfile:1
# Imagen de la aplicación: multi-stage, usuario no root (research R-14).

FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
COPY api api
COPY src/main src/main
# La caché de BuildKit conserva las dependencias de Gradle entre construcciones.
RUN --mount=type=cache,target=/root/.gradle \
    chmod +x gradlew && ./gradlew --no-daemon bootJar \
    && cp build/libs/catalogo-colores.jar /workspace/app.jar

FROM eclipse-temurin:25-jre AS runtime
RUN groupadd --system app && useradd --system --gid app app
WORKDIR /app
COPY --from=build /workspace/app.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
