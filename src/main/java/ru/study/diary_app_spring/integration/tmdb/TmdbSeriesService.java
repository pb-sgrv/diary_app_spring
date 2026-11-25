package ru.study.diary_app_spring.integration.tmdb;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.dto.MonthSeriesDTO;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TmdbSeriesService {
    private final TmdbClient tmdbClient;

    public List<MonthSeriesDTO> searchSeriesForMonth(String query) {
        TmdbSeriesSearchResponse response = tmdbClient.searchSeries(query);
        if (response == null || response.getResults() == null){
            return Collections.emptyList();
        }
        return response.getResults().stream().map(tmdb -> new MonthSeriesDTO(
                String.valueOf(tmdb.getId()),
                tmdb.getName(),
                tmdb.getPoster_path() != null ? "https://image.tmdb.org/t/p/w500" + tmdb.getPoster_path() : null,
                loadCreator(tmdb.getId())
        )).toList();
    }

    public void fillMissingSeriesDetails(MonthSeriesDTO series) {
        if (series == null || series.getCreator() != null && !series.getCreator().isBlank()) {
            return;
        }

        try {
            Long seriesId = Long.valueOf(series.getExternalId());
            series.setCreator(loadCreator(seriesId));
        } catch (Exception ignored) {
            // Детали creator нужны только для просмотра, поэтому не ломаем месяц при ошибке TMDB.
        }
    }

    private String loadCreator(Long seriesId) {
        if (seriesId == null) {
            return null;
        }

        try {
            TmdbSeriesDetailsDTO details = tmdbClient.getSeriesDetails(seriesId);
            if (details == null || details.getCreated_by() == null) {
                return null;
            }

            return details.getCreated_by().stream()
                    .map(TmdbSeriesDetailsDTO.TmdbSeriesCreatorDTO::getName)
                    .filter(Objects::nonNull)
                    .filter(name -> !name.isBlank())
                    .reduce((left, right) -> left + ", " + right)
                    .orElse(null);
        } catch (Exception ignored) {
            // FIX: детали сериала нужны только для красивого отображения creator;
            // если TMDB не ответил, сам поиск сериалов не должен падать.
            return null;
        }
    }
}
