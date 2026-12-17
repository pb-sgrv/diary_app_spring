package ru.study.diary_app_spring;

import org.junit.jupiter.api.Test;
import ru.study.diary_app_spring.dto.MonthMovieDTO;
import ru.study.diary_app_spring.integration.tmdb.TmdbMovieDTO;
import ru.study.diary_app_spring.integration.tmdb.TmdbSearchResponse;
import static org.mockito.Mockito.*;
import ru.study.diary_app_spring.integration.tmdb.TmdbClient;
import ru.study.diary_app_spring.integration.tmdb.TmdbService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TmdbServiceTest {
    @Test
    void testSearchMovies() {
        TmdbClient client = mock(TmdbClient.class);
        TmdbMovieDTO fixture = new TmdbMovieDTO();
        fixture.setId(27205L);
        fixture.setTitle("Inception");
        fixture.setPoster_path("/xlaY2zyzMfkhk0HSC5VUwzoZPU1.jpg");
        fixture.setRelease_date("2010-07-16");
        TmdbSearchResponse result = new TmdbSearchResponse();
        result.setResults(List.of(fixture));
        when(client.searchMovies("Inception")).thenReturn(result);
        TmdbService tmdbService = new TmdbService(client);
        List<MonthMovieDTO> movies = tmdbService.searchMoviesFotMonth("Inception");

        // Проверяем, что вернулось хотя бы 1 фильм
        assertFalse(movies.isEmpty());

        // Берём первый фильм
        MonthMovieDTO movie = movies.get(0);

        // Проверяем данные
        assertEquals("27205", movie.getExternalId());
        assertEquals("Inception", movie.getTitle());
        assertTrue(movie.getPosterUrl().endsWith("/xlaY2zyzMfkhk0HSC5VUwzoZPU1.jpg"));
        assertEquals(2010, movie.getReleaseYear());
    }
}
