package com.nikolaykukin.bankcards.config;

import java.util.Arrays;
import java.util.List;

/**
 * Константы для настройки публичных путей безопасности.
 */
public final class SecurityConstants {

    public static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/api/auth/**",           // ВСЕ эндпоинты аутентификации
            "/swagger-ui/**",         // ВСЕ ресурсы Swagger UI
            "/swagger-ui.html",       // Главная страница Swagger
            "/v3/api-docs/**",        // ВСЕ OpenAPI документация (и .json и .yaml)
            "/v3/api-docs.yaml",      // Явно указываем YAML
            "/v3/api-docs.json",      // Явно указываем JSON
            "/favicon.ico",
            "/.well-known/**"
    );

    private SecurityConstants() {}
}