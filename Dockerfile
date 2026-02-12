# Stage 1: Build
FROM eclipse-temurin:17-jdk-jammy AS builder
WORKDIR /build

# Копируем исходный код и конфигурацию build-системы
COPY build.gradle settings.gradle gradlew ./
COPY gradle gradle/
COPY src src/

# Собираем проект
RUN chmod +x gradlew && ./gradlew clean build -x test

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Копируем собранный jar из stage 1
COPY --from=builder /build/build/libs/*.jar app.jar

# Открываем порт backend
EXPOSE 8080

# Запуск приложения
ENTRYPOINT ["java", "-jar", "/app/app.jar"]