package com.nikolaykukin.bankcards.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URL;

/**
 * Контроллер для получения OpenAPI спецификации в формате YAML.
 * Эндпоинт реализован для соответствия требованиям ТЗ, хотя формат YAML считается устаревшим.
 * Позволяет автоматически получать актуальную спецификацию API без ручного редактирования.
 */
@RestController
@RequestMapping("/v3")
public class OpenApiYamlController {

    /**
     * Возвращает спецификацию OpenAPI в формате YAML.
     * Преобразует спецификацию из формата JSON, полученного с /v3/api-docs, в YAML.
     */
    @GetMapping(value = "/api-docs/yaml", produces = "application/yaml")
    public ResponseEntity<String> getYaml() throws Exception {
        // Получаем JSON напрямую с локального эндпоинта
        URL url = new URL("http://localhost:8080/v3/api-docs");
        ObjectMapper jsonMapper = new ObjectMapper();
        Object obj = jsonMapper.readValue(url, Object.class);

        // Конвертируем JSON в YAML
        ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
        String yaml = yamlMapper.writeValueAsString(obj);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/yaml"))
                .body(yaml);
    }
}
