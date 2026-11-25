package ru.study.diary_app_spring.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "rawg")
@Data
public class RawgConfig {
    private String baseUrl;
    private String apiKey;
}
