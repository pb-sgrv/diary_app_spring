package ru.study.diary_app_spring.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RefreshRequest{
    @NotBlank
    private String refreshToken;
}
