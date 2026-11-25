package ru.study.diary_app_spring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LightMonthEntryDTO {
    private YearMonth month;
    private String thoughts;
    private Integer moodRating;
    private List<MonthSongDTO> songs = new ArrayList<>();
}
