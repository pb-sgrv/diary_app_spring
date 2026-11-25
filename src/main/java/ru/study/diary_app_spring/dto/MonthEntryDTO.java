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
public class MonthEntryDTO {

    private YearMonth month;
    private String thoughts;
    private Integer moodRating;

    private List<MonthMovieDTO> movies = new ArrayList<>();
    private List<MonthSeriesDTO> series = new ArrayList<>();
    private List<MonthSongDTO> songs = new ArrayList<>();
    private List<MonthBookDTO> books = new ArrayList<>();
    private List<MonthGameDTO> games = new ArrayList<>();
    private List<MonthPhotoDTO> photos = new ArrayList<>();
    private List<MonthPlaceDTO> places = new ArrayList<>();
}
