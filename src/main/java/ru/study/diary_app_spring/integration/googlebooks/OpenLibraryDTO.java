package ru.study.diary_app_spring.integration.googlebooks;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class OpenLibraryDTO {
    private String key;
    private String title;

    @JsonProperty("author_name")
    private List<String> authorNames;

    @JsonProperty("cover_i")
    private Integer coverId;

    @JsonProperty("first_publish_year")
    private Integer firstPublishYear;

    private List<String> publisher;

    @JsonProperty("number_of_pages_median")
    private Integer pageCount;

    public String getCoverUrl() {
        if(coverId == null){
            return null;
        }
        return "https://covers.openlibrary.org/b/id/"
                + coverId
                + "-M.jpg";
    }


}
