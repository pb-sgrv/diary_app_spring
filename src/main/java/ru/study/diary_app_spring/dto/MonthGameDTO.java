package ru.study.diary_app_spring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthGameDTO {
    private String externalId;
    private String title;
    private String coverUrl;
    private String platform;
    private String genre;
    private Integer releaseYear;
    private Double rating;
}
