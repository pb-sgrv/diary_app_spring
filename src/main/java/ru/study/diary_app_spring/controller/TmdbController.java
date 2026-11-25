package ru.study.diary_app_spring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.study.diary_app_spring.dto.MonthMovieDTO;
import ru.study.diary_app_spring.dto.MonthSeriesDTO;
import ru.study.diary_app_spring.integration.tmdb.TmdbSeriesService;
import ru.study.diary_app_spring.integration.tmdb.TmdbService;

import java.util.List;

@RestController
@RequestMapping("/tmdb")
@RequiredArgsConstructor
public class TmdbController {

    private final TmdbService tmdbService;
    private final TmdbSeriesService tmdbSeriesService;

    // GET /tmdb/search?query=Inception
    @GetMapping("/search")
    public ResponseEntity<List<MonthMovieDTO>> searchMovies(@RequestParam String query) {
        List<MonthMovieDTO> movies = tmdbService.searchMoviesFotMonth(query);
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/searchTV")
    public ResponseEntity<List<MonthSeriesDTO>> searchSeries(@RequestParam String query) {
        List<MonthSeriesDTO> series = tmdbSeriesService.searchSeriesForMonth(query);
        return ResponseEntity.ok(series);
    }
}
