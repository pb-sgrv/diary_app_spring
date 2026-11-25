package ru.study.diary_app_spring.integration.googlebooks;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class OpenLibrarySearchResponse {
    @JsonProperty("docs")
    private List<OpenLibraryDTO> docs;
}
