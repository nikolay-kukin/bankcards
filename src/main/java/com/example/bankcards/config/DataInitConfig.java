package com.example.bankcards.config;

import com.example.bankcards.entity.UserEntity;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitConfig {

    @Bean
    public CommandLineRunner initAdmin(UserRepository userRepository,
                                       PasswordEncoder passwordEncoder,
                                       @Value("${app.init.enabled:true}") boolean enabled,
                                       @Value("${app.init.admin.username:admin}") String adminUsername,
                                       @Value("${app.init.admin.password:admin}") String adminPassword,
                                       @Value("${app.init.admin.full-name:Administrator}") String adminFullName) {
        return args -> {
            if (!enabled) {
                return;
            }
            if (userRepository.existsByUsername(adminUsername)) {
                return;
            }
            UserEntity admin = new UserEntity();
            admin.setUsername(adminUsername);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setFullName(adminFullName);
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);
        };
    }
}

