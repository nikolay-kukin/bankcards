package com.nikolaykukin.bankcards.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.Key;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

/**
 * Провайдер для создания и валидации JWT-токенов.
 */
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final JwtProperties properties;
    private final Key signingKey;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        byte[] secret = Base64.getDecoder().decode(properties.getSecretBase64());
        this.signingKey = Keys.hmacShaKeyFor(secret);
        log.debug("JWT Token Provider инициализирован");
    }

    /**
     * Создать JWT-токен для пользователя.
     */
    public String createToken(String username, String role) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(properties.getExpirationSeconds());
        String token = Jwts.builder()
                .setSubject(username)
                .addClaims(Map.of("role", role))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
        log.debug("JWT-токен создан для пользователя: {}", username);
        return token;
    }

    /**
     * Распарсить и проверить JWT-токен.
     */
    public Claims parseClaims(String token) {
        log.debug("Парсинг JWT-токена");
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

