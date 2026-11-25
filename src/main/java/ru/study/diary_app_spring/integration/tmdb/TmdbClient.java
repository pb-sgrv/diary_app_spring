package ru.study.diary_app_spring.integration.tmdb;

import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.study.diary_app_spring.configuration.TmdbConfig;

import java.util.List;

@Component
public class TmdbClient {
    private final TmdbConfig config;
    private final RestTemplate restTemplate = new RestTemplate();

    public TmdbClient(TmdbConfig config) {
        this.config = config;
    }

    public TmdbSearchResponse searchMovies(String query) {
        String url = config.getBaseUrl() + "/search/movie?query=" + query;
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(config.getToken());
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<TmdbSearchResponse> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, TmdbSearchResponse.class);

        return response.getBody();
    }

    public TmdbSeriesSearchResponse searchSeries(String query) {
        String url = config.getBaseUrl() + "/search/tv?query=" + query;
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(config.getToken());
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<TmdbSeriesSearchResponse> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, TmdbSeriesSearchResponse.class);
        return response.getBody();
    }

    public TmdbSeriesDetailsDTO getSeriesDetails(Long seriesId) {
        String url = config.getBaseUrl() + "/tv/" + seriesId;
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(config.getToken());
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<TmdbSeriesDetailsDTO> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, TmdbSeriesDetailsDTO.class);
        return response.getBody();
    }
}
