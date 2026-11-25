package ru.study.diary_app_spring.integration.rawg;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class RawgSearchResponse {
    private Integer count;
    private String next;
    private String previous;
    private List<RawgGameDTO> results;
}
