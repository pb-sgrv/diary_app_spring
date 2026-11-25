package ru.study.diary_app_spring.integration.tmdb;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TmdbMovieDTO {
    private Long id;
    private String title;
    private String poster_path;
    private String release_date;
    private Double vote_average;
}
