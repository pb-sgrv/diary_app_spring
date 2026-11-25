package ru.study.diary_app_spring;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.study.diary_app_spring.dto.MonthMovieDTO;
import ru.study.diary_app_spring.integration.tmdb.TmdbClient;
import ru.study.diary_app_spring.integration.tmdb.TmdbService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TmdbServiceTest {

    @Mock
    private TmdbClient tmdbClient; // мок TMDb API

    @Autowired
    private TmdbService tmdbService; // реальный сервис, который мапит DTO
    @Test
    void testSearchMovies() {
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