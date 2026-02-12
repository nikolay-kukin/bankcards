package com.example.bankcards.config;

import com.example.bankcards.security.EncryptionProperties;
import com.example.bankcards.security.JwtAuthenticationFilter;
import com.example.bankcards.security.JwtProperties;
import com.example.bankcards.security.JwtTokenProvider;
import com.example.bankcards.util.CryptoUtil;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.example.bankcards.exception.SecurityExceptionHandler;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties({JwtProperties.class, EncryptionProperties.class})
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public JwtTokenProvider jwtTokenProvider(JwtProperties properties) {
        return new JwtTokenProvider(properties);
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider provider) {
        return new JwtAuthenticationFilter(provider);
    }

    @Bean
    public CryptoUtil cryptoUtil(EncryptionProperties properties) {
        return new CryptoUtil(properties.getAesKeyBase64());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtFilter,
                                                   SecurityExceptionHandler securityExceptionHandler) throws Exception {

        http.csrf(AbstractHttpConfigurer::disable);

        http.sessionManagement(sm ->
                sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint(securityExceptionHandler)
                .accessDeniedHandler(securityExceptionHandler)
        );

        http.authorizeHttpRequests(auth -> auth

                // Swagger/OpenAPI документация - должна быть доступна без токена
                .requestMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**"
                ).permitAll()

                // Аутентификация - логин и регистрация (если есть)
                .requestMatchers(
                        "/api/auth/**"
                ).permitAll()

                // Только для администраторов
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // Только для обычных пользователей
                .requestMatchers("/api/cards/**").hasRole("USER")

                // Любые другие запросы требуют аутентификации (любая роль)
                .anyRequest().authenticated()
        );

        // Фильтр должен пропускать публичные эндпоинты
        // Сама логика пропуска реализована внутри JwtAuthenticationFilter
        // через проверку isPublicPath()
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}