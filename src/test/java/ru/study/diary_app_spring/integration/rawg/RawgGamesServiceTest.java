package ru.study.diary_app_spring.integration.rawg;

import org.junit.jupiter.api.Test;
import ru.study.diary_app_spring.configuration.RawgConfig;
import ru.study.diary_app_spring.dto.MonthGameDTO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RawgGamesServiceTest {

    @Test
    void searchGamesForMonthPrioritizesExactMatchAndHandlesMissingReleaseDate() {
        FakeRawgClient rawgClient = new FakeRawgClient();
        RawgGamesService service = new RawgGamesService(rawgClient);

        RawgGameDTO fuzzyMatch = game(2L, "Doom Eternal", null, 4.5);
        RawgGameDTO exactMatch = game(1L, "Doom", "1993-12-10", 4.4);

        RawgSearchResponse response = new RawgSearchResponse();
        response.setResults(List.of(fuzzyMatch, exactMatch));

        rawgClient.respondWith("Doom", true, response);

        List<MonthGameDTO> games = service.searchGamesForMonth("  Doom  ");

        assertEquals("Doom", games.getFirst().getTitle());
        assertEquals(1993, games.getFirst().getReleaseYear());
        assertEquals("PC", games.getFirst().getPlatform());
        assertEquals("Shooter", games.getFirst().getGenre());
        assertNull(games.get(1).getReleaseYear());
    }

    @Test
    void searchGamesForMonthFallsBackToFuzzySearchWhenPreciseSearchIsEmpty() {
        FakeRawgClient rawgClient = new FakeRawgClient();
        RawgGamesService service = new RawgGamesService(rawgClient);

        RawgSearchResponse emptyPreciseResponse = new RawgSearchResponse();
        emptyPreciseResponse.setResults(List.of());

        RawgSearchResponse fuzzyResponse = new RawgSearchResponse();
        fuzzyResponse.setResults(List.of(game(3L, "Star Wars Jedi: Fallen Order", "2019-11-15", 4.1)));

        rawgClient.respondWith("star wars", true, emptyPreciseResponse);
        rawgClient.respondWith("star wars", false, fuzzyResponse);

        List<MonthGameDTO> games = service.searchGamesForMonth("star wars");

        assertEquals(1, games.size());
        assertEquals("Star Wars Jedi: Fallen Order", games.getFirst().getTitle());
        assertEquals(1, rawgClient.getCallCount("star wars", false));
    }

    private RawgGameDTO game(Long id, String name, String released, Double rating) {
        RawgGameDTO game = new RawgGameDTO();
        game.setId(id);
        game.setName(name);
        game.setReleased(released);
        game.setBackground_image("https://example.com/" + id + ".jpg");
        game.setRating(rating);

        RawgGameDTO.RawgPlatformDTO platform = new RawgGameDTO.RawgPlatformDTO();
        platform.setName("PC");
        RawgGameDTO.RawgPlatformWrapperDTO platformWrapper = new RawgGameDTO.RawgPlatformWrapperDTO();
        platformWrapper.setPlatform(platform);
        game.setPlatforms(List.of(platformWrapper));

        RawgGameDTO.RawgGenreDTO genre = new RawgGameDTO.RawgGenreDTO();
        genre.setName("Shooter");
        game.setGenres(List.of(genre));

        return game;
    }

    private static class FakeRawgClient extends RawgClient {
        private final Map<String, RawgSearchResponse> responses = new HashMap<>();
        private final Map<String, Integer> callCounts = new HashMap<>();

        private FakeRawgClient() {
            super(new RawgConfig());
        }

        @Override
        public RawgSearchResponse searchGames(String query, boolean precise) {
            String key = key(query, precise);
            callCounts.merge(key, 1, Integer::sum);
            return responses.get(key);
        }

        private void respondWith(String query, boolean precise, RawgSearchResponse response) {
            responses.put(key(query, precise), response);
        }

        private int getCallCount(String query, boolean precise) {
            return callCounts.getOrDefault(key(query, precise), 0);
        }

        private String key(String query, boolean precise) {
            return query + "|" + precise;
        }
    }
}
