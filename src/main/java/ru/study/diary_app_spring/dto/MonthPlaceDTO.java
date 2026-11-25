package ru.study.diary_app_spring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthPlaceDTO {
    private String name;
    private String locationText;
    private LocalDate visitDate;
    private String category;
    private String mapUrl;
    private Double latitude;
    private Double longitude;
    private String notes;
}
