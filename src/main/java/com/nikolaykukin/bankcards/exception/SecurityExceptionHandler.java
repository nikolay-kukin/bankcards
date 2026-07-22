package com.nikolaykukin.bankcards.exception;

import com.nikolaykukin.bankcards.config.SecurityConstants;
import com.nikolaykukin.bankcards.dto.ErrorResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Глобальный обработчик ошибок безопасности (401/403).
 */
@Component
public class SecurityExceptionHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityExceptionHandler.class);
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public SecurityExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Обработка ошибок аутентификации (401).
     */
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        // ✅ 1. ПРОПУСКАЕМ OPTIONS ЗАПРОСЫ (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(method)) {
            response.setStatus(HttpStatus.OK.value());
            return;
        }

        // ✅ 2. ПРОПУСКАЕМ ПУБЛИЧНЫЕ ЭНДПОИНТЫ
        if (isPublicPath(requestURI)) {
            response.setStatus(HttpStatus.OK.value());
            return;
        }

        // ⚠️ 3. НЕ ЛОГИРУЕМ CHROME DEVTOOLS И ДРУГИЕ ШУМНЫЕ ЗАПРОСЫ
        if (shouldSkipLogging(requestURI)) {
            write(response, request, HttpStatus.UNAUTHORIZED, "Unauthorized",
                    "Authentication required");
            return;
        }

        // 📝 4. ЛОГИРУЕМ ТОЛЬКО РЕАЛЬНЫЕ ОШИБКИ НАШЕГО API
        log.warn("Authentication failed for {} {}: {}", method, requestURI, authException.getMessage());

        write(response, request, HttpStatus.UNAUTHORIZED, "Unauthorized",
                authException.getMessage() != null ? authException.getMessage() : "Authentication required");
    }

    /**
     * Обработка ошибок доступа (403).
     */
    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        // ✅ ПРОПУСКАЕМ OPTIONS ЗАПРОСЫ
        if ("OPTIONS".equalsIgnoreCase(method)) {
            response.setStatus(HttpStatus.OK.value());
            return;
        }

        // ✅ ПРОПУСКАЕМ ПУБЛИЧНЫЕ ЭНДПОИНТЫ
        if (isPublicPath(requestURI)) {
            response.setStatus(HttpStatus.OK.value());
            return;
        }

        // ⚠️ НЕ ЛОГИРУЕМ ШУМНЫЕ ЗАПРОСЫ
        if (shouldSkipLogging(requestURI)) {
            write(response, request, HttpStatus.FORBIDDEN, "Forbidden",
                    "Access denied");
            return;
        }

        log.warn("Access denied for {} {}: {}", method, requestURI, accessDeniedException.getMessage());

        write(response, request, HttpStatus.FORBIDDEN, "Forbidden",
                accessDeniedException.getMessage() != null ? accessDeniedException.getMessage() : "Access denied");
    }

    /**
     * Проверяет, является ли URI публичным эндпоинтом.
     */
    private boolean isPublicPath(String uri) {
        return SecurityConstants.PUBLIC_PATHS.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, uri));
    }

    /**
     * Проверяет, нужно ли пропустить логирование для шумных запросов.
     */
    private boolean shouldSkipLogging(String uri) {
        return uri.contains(".well-known") ||
               uri.contains("chrome") ||
               uri.contains("devtools") ||
               uri.endsWith("json");
    }

    private void write(HttpServletResponse response,
                       HttpServletRequest request,
                       HttpStatus status,
                       String error,
                       String message) throws IOException {

        ErrorResponseDto dto = new ErrorResponseDto();
        dto.setTimestamp(OffsetDateTime.now());
        dto.setStatus(status.value());
        dto.setError(error);
        dto.setMessage(message);
        dto.setPath(request.getRequestURI());
        dto.setDetails(List.of());

        response.setStatus(status.value());
        response.setContentType("application/json");
        objectMapper.writeValue(response.getOutputStream(), dto);
    }
}