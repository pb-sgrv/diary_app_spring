package ru.study.diary_app_spring.integration.tmdb;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.dto.MonthMovieDTO;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TmdbService {

    private final TmdbClient tmdbClient;

    public List<MonthMovieDTO> searchMoviesFotMonth(String query) {
        TmdbSearchResponse response = tmdbClient.searchMovies(query);

        if (response == null || response.getResults() == null){
            return Collections.emptyList();
        }

        return response.getResults().stream().map(tmdb -> new MonthMovieDTO(
                String.valueOf(tmdb.getId()),
                tmdb.getTitle(),
                tmdb.getPoster_path() != null ? "https://image.tmdb.org/t/p/w500" + tmdb.getPoster_path() : null,
                tmdb.getRelease_date() != null && !tmdb.getRelease_date().isBlank()
                        ? Integer.parseInt(tmdb.getRelease_date().substring(0, 4))
                        : null,
                null
        )).toList();
    }

}
