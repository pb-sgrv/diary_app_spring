package ru.study.diary_app_spring.integration.rawg;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class RawgGameDTO {
    private Long id;
    private String name;
    private String released;
    private String background_image;
    private Double rating;
    private List<RawgGenreDTO> genres;
    private List<RawgPlatformWrapperDTO> platforms;

    @Data
    @NoArgsConstructor
    public static class RawgGenreDTO {
        private String name;
    }

    @Data
    @NoArgsConstructor
    public static class RawgPlatformWrapperDTO {
        private RawgPlatformDTO platform;
    }

    @Data
    @NoArgsConstructor
    public static class RawgPlatformDTO {
        private String name;
    }
}
