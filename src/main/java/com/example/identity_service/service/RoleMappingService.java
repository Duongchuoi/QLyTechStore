package com.example.identity_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Slf4j
@Component
public class RoleMappingService {

    private final Map<String, String> roleMappings = new HashMap<>();

    public RoleMappingService() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("role.properties")) {
            if (input == null) {
                throw new RuntimeException("Không tìm thấy file role.properties");
            }
            Properties properties = new Properties();
            properties.load(input);
            properties.forEach((key, value) -> roleMappings.put(key.toString(), value.toString()));
            properties.forEach((key, value) -> log.info("{}={}", key, value.toString()));
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi đọc role.properties", e);
        }
    }

    public String getRoleForUri(String uri) {
        return roleMappings.get(uri);
    }
}
