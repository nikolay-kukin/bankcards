package com.example.bankcards.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URL;

@RestController
@RequestMapping("/v3")
public class OpenApiYamlController {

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
