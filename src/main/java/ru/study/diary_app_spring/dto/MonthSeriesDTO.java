package ru.study.diary_app_spring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthSeriesDTO {
    private String externalId;
    private String title;
    private String posterUrl;
    private String creator;
}
