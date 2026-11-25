package ru.study.diary_app_spring.integration.itunes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItunesTrackDTO {
    private String trackName;
    private String artistName;
    private String collectionName;   // ← альбом
    private String previewUrl;
    private String artworkUrl100;
}
