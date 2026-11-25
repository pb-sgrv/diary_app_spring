package ru.study.diary_app_spring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAccountDTO {
    private String firstName;
    private String lastName;
    private String patronymic;
    private String login;
    private String password;
    private LocalDate dateOfBirth;
}
