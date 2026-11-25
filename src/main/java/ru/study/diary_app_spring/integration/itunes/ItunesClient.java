package ru.study.diary_app_spring.integration.itunes;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class ItunesClient {
    private final RestTemplate restTemplate = new RestTemplate();

    public ItunesSearchResponse searchTracks(String query) {
        String finalQuery = query.replace(" ", "+");
        try {
            String url = "https://itunes.apple.com/search?term=" +
                    URLEncoder.encode(query, StandardCharsets.UTF_8) +
                    "&entity=musicTrack&limit=30";
            System.out.println(url);
            String json = restTemplate.getForObject(url, String.class);
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(json, ItunesSearchResponse.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
