package com.nikolaykukin.bankcards.config;

import com.nikolaykukin.bankcards.entity.UserEntity;
import com.nikolaykukin.bankcards.entity.UserRole;
import com.nikolaykukin.bankcards.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Конфигурация для инициализации данных (создание администратора при первом запуске).
 */
@Configuration
public class DataInitConfig {

    private static final Logger log = LoggerFactory.getLogger(DataInitConfig.class);

    /**
     * Инициализация администратора, если он отсутствует.
     */
    @Bean
    public CommandLineRunner initAdmin(UserRepository userRepository,
                                       PasswordEncoder passwordEncoder,
                                       @Value("${app.init.enabled:true}") boolean enabled,
                                       @Value("${app.init.admin.username:admin}") String adminUsername,
                                       @Value("${app.init.admin.password:admin}") String adminPassword,
                                       @Value("${app.init.admin.full-name:Administrator}") String adminFullName) {
        return args -> {
            if (!enabled) {
                log.info("Инициализация администратора отключена (app.init.enabled=false)");
                return;
            }
            if (userRepository.existsByUsername(adminUsername)) {
                log.info("Администратор '{}' уже существует, пропуск инициализации", adminUsername);
                return;
            }
            UserEntity admin = new UserEntity();
            admin.setUsername(adminUsername);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setFullName(adminFullName);
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);
            log.info("Администратор '{}' успешно создан", adminUsername);
        };
    }
}

