package ru.study.diary_app_spring.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "tmdb")
@Data
public class TmdbConfig {
    private String baseUrl;
    private String token;
}
