package ru.study.diary_app_spring.integration.itunes;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ItunesSearchResponse {
    private int resultCount;
    private List<ItunesTrackDTO> results;
}
