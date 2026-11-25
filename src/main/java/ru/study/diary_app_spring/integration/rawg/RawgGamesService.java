package ru.study.diary_app_spring.integration.rawg;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.dto.MonthGameDTO;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RawgGamesService {
    private final RawgClient rawgClient;

    public List<MonthGameDTO> searchGamesForMonth(String query) {
        String normalizedQuery = normalizeQuery(query);
        if (normalizedQuery.isBlank()) {
            return Collections.emptyList();
        }

        RawgSearchResponse response = rawgClient.searchGames(normalizedQuery, true);
        if (isEmptyResponse(response)) {
            // FIX: search_precise помогает с точными названиями, но может обнулить
            // широкие запросы по франшизам вроде "star wars", поэтому fallback на fuzzy.
            response = rawgClient.searchGames(normalizedQuery, false);
        }

        if (isEmptyResponse(response)) {
            return Collections.emptyList();
        }

        return response.getResults().stream()
                .filter(result -> result.getId() != null && hasText(result.getName()))
                // FIX: precise search уже уменьшает мусор, а локальный score поднимает
                // точные совпадения выше похожих игр с теми же словами.
                .sorted(Comparator.comparingInt((RawgGameDTO result) -> searchScore(result, normalizedQuery)).reversed())
                .map(result -> new MonthGameDTO(
                        String.valueOf(result.getId()),
                        result.getName(),
                        result.getBackground_image(),
                        extractPlatforms(result),
                        extractGenres(result),
                        extractReleaseYear(result.getReleased()),
                        result.getRating()
                )).toList();
    }

    public void fillMissingGameDetails(MonthGameDTO game) {
        if (game == null || !hasText(game.getExternalId()) || hasMainDetails(game)) {
            return;
        }

        try {
            RawgGameDTO details = rawgClient.getGameDetails(game.getExternalId());
            if (details == null) {
                return;
            }

            // FIX: не перетираем то, что уже сохранено вручную/раньше, только дополняем пустое.
            if (!hasText(game.getTitle())) game.setTitle(details.getName());
            if (!hasText(game.getCoverUrl())) game.setCoverUrl(details.getBackground_image());
            if (!hasText(game.getPlatform())) game.setPlatform(extractPlatforms(details));
            if (!hasText(game.getGenre())) game.setGenre(extractGenres(details));
            if (game.getReleaseYear() == null) game.setReleaseYear(extractReleaseYear(details.getReleased()));
            if (game.getRating() == null) game.setRating(details.getRating());
        } catch (Exception ignored) {
            // Детали только украшают просмотр месяца, поэтому не ломаем страницу при ошибке RAWG.
        }
    }

    private boolean hasMainDetails(MonthGameDTO game) {
        return game.getReleaseYear() != null
                && game.getRating() != null
                && hasText(game.getPlatform())
                && hasText(game.getGenre());
    }

    private boolean isEmptyResponse(RawgSearchResponse response) {
        return response == null || response.getResults() == null || response.getResults().isEmpty();
    }

    private String normalizeQuery(String query) {
        return query == null ? "" : query.trim().replaceAll("\\s+", " ");
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private int searchScore(RawgGameDTO result, String query) {
        String title = result.getName().toLowerCase(Locale.ROOT);
        String normalizedQuery = query.toLowerCase(Locale.ROOT);

        if (title.equals(normalizedQuery)) {
            return 100;
        }
        if (title.startsWith(normalizedQuery)) {
            return 80;
        }
        if (title.contains(normalizedQuery)) {
            return 60;
        }

        return 0;
    }

    private Integer extractReleaseYear(String released) {
        if (released == null || released.length() < 4) {
            return null;
        }

        try {
            return Integer.valueOf(released.substring(0, 4));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private String extractGenres(RawgGameDTO result) {
        if (result.getGenres() == null) {
            return null;
        }

        String genres = result.getGenres().stream()
                .map(RawgGameDTO.RawgGenreDTO::getName)
                .filter(this::hasText)
                .limit(3)
                .reduce((left, right) -> left + ", " + right)
                .orElse(null);

        return hasText(genres) ? genres : null;
    }

    private String extractPlatforms(RawgGameDTO result) {
        if (result.getPlatforms() == null) {
            return null;
        }

        String platforms = result.getPlatforms().stream()
                .map(RawgGameDTO.RawgPlatformWrapperDTO::getPlatform)
                .filter(Objects::nonNull)
                .map(RawgGameDTO.RawgPlatformDTO::getName)
                .filter(this::hasText)
                .limit(4)
                .reduce((left, right) -> left + ", " + right)
                .orElse(null);

        return hasText(platforms) ? platforms : null;
    }
}
