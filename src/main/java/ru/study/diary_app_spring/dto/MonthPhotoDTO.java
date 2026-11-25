package ru.study.diary_app_spring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthPhotoDTO {
    private Long id;
    private String filePath;
    private String description;
}
