package com.nikolaykukin.bankcards.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Свойства для настройки шифрования данных (AES).
 */
@Setter
@Getter
@ConfigurationProperties(prefix = "app.encryption")
public class EncryptionProperties {

    /**
     * Base64-encoded AES key (128/192/256 bits).
     */
    private String aesKeyBase64;

}

