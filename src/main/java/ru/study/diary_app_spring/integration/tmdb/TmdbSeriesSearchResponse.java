package ru.study.diary_app_spring.integration.tmdb;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class TmdbSeriesSearchResponse {
    private Integer page;
    private List<TmdbSeriesDTO> results;
    private Integer total_pages;
}
