package ru.study.diary_app_spring.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String login;
    private String password;
}
