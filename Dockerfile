# ---------- Этап 1: сборка проекта ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Сначала копируется только pom.xml и скачиваются зависимости:
# пока pom.xml не меняется, этот слой кешируется и пересборка ускоряется
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Затем исходники и сборка исполняемого jar
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Этап 2: запуск ----------
# JRE 25: с Java 21 в контейнере SMTP-сессии с Gmail обрывались по таймауту
# (сетевой путь пропускал curl и Java 25, но не Java 21) — на 25 работает
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
