package ru.study.diary_app_spring.integration.tmdb;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class TmdbSearchResponse {
    private Integer page;
    private List<TmdbMovieDTO> results;
    private Integer total_pages;
}
