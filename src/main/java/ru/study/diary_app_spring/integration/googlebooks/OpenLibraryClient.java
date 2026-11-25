package ru.study.diary_app_spring.integration.googlebooks;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.study.diary_app_spring.configuration.OpenLibraryConfig;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OpenLibraryClient {

    private final OpenLibraryConfig config;
    private final RestTemplate restTemplate = new RestTemplate();

    public OpenLibraryClient(OpenLibraryConfig config) { this.config = config; }

    public OpenLibrarySearchResponse searchBooks(String query) {
        String url = config.getBaseUrl() + "/search.json?q="
                + URLEncoder.encode(query, StandardCharsets.UTF_8)
                +"&limit=10";
        System.out.println(url);
        HttpHeaders headers = new HttpHeaders();
        headers.set(
                "User-Agent",
                "DiaryApp/1.0 (contact: maxim_nguyen.8998@mail.ru)"
        );
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<OpenLibrarySearchResponse> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        OpenLibrarySearchResponse.class);

        System.out.println(response.getBody());
        return response.getBody();
    }
}
