package ru.study.diary_app_spring.configuration;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfigProperties {
    private String secret;
    private long expiration;
    private Refresh refresh;

    @Data
    public static class Refresh {
        private long expiration;
    }
}