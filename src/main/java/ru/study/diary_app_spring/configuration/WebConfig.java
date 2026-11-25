package ru.study.diary_app_spring.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${spring.assets.path}")
    private String assetPath;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path normalizedUploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        String uploadLocation = normalizedUploadPath.toUri().toString();

        // CHANGED: отдельный ресурсный путь для пользовательских фото.
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadLocation);

        registry.addResourceHandler("/**")
                .addResourceLocations(assetPath);
    }
}
