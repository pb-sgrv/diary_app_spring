package ru.study.diary_app_spring.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "openlibrary")
@Data
public class OpenLibraryConfig {
    private String baseUrl;
}
