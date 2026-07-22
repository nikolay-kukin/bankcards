package com.nikolaykukin.bankcards.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Свойства для настройки JWT.
 */
@Setter
@Getter
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {
    /**
     * Секретный ключ в base64 для подписи JWT.
     */
    private String secretBase64;
    /**
     * Время жизни токена в секундах.
     */
    private long expirationSeconds = 3600;
}

