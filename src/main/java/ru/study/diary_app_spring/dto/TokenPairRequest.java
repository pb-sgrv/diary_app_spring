package ru.study.diary_app_spring.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TokenPairRequest {

    @NotBlank
    private String accessToken;

    @NotBlank
    private String refreshToken;
}
