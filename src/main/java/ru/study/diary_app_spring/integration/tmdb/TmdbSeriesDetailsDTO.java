package ru.study.diary_app_spring.integration.tmdb;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class TmdbSeriesDetailsDTO {
    private List<TmdbSeriesCreatorDTO> created_by;

    @Data
    @NoArgsConstructor
    public static class TmdbSeriesCreatorDTO {
        private String name;
    }
}
