package ru.study.diary_app_spring.integration.tmdb;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TmdbSeriesDTO {
    private Long id;
    private String name;
    private String poster_path;
    private String creator;
}
