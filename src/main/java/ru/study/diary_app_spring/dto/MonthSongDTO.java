package ru.study.diary_app_spring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthSongDTO {
    private String externalId;
    private String title;
    private String coverUrl;
    private String artist;
    private String album;
    private String previewUrl;
}
