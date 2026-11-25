package ru.study.diary_app_spring.integration.rawg;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import ru.study.diary_app_spring.configuration.RawgConfig;

import java.net.URI;

@Component
public class RawgClient {
    private static final int SEARCH_PAGE_SIZE = 10;

    private final RawgConfig config;
    private final RestTemplate restTemplate = new RestTemplate();

    public RawgClient(RawgConfig config) {
        this.config = config;
    }

    public RawgSearchResponse searchGames(String query, boolean precise) {
        // FIX: собираем URI безопасно, чтобы пробелы/символы в названии не ломали запрос.
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(config.getBaseUrl())
                .path("/games")
                .queryParam("key", config.getApiKey())
                .queryParam("search", query)
                .queryParam("page_size", SEARCH_PAGE_SIZE);

        if (precise) {
            builder.queryParam("search_precise", true);
        }

        URI uri = builder
                .build()
                .encode()
                .toUri();

        ResponseEntity<RawgSearchResponse> response =
                restTemplate.getForEntity(uri, RawgSearchResponse.class);
        return response.getBody();
    }

    public RawgGameDTO getGameDetails(String gameId) {
        // FIX: детали нужны для старых записей, где в базе уже есть RAWG id,
        // но раньше не сохранялись год/жанр/платформы/рейтинг.
        URI uri = UriComponentsBuilder.fromUriString(config.getBaseUrl())
                .path("/games/{gameId}")
                .queryParam("key", config.getApiKey())
                .build(gameId);

        ResponseEntity<RawgGameDTO> response =
                restTemplate.getForEntity(uri, RawgGameDTO.class);
        return response.getBody();
    }
}
