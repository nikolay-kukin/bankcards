# Используем multi-arch образ с Java 17
FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app

# Копируем собранный jar (Gradle)
COPY build/libs/*.jar app.jar

# Открываем порт backend
EXPOSE 8080

# Универсальный запуск
ENTRYPOINT ["java", "-jar", "/app/app.jar"]