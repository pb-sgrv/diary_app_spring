package ru.study.diary_app_spring.service;

import ru.study.diary_app_spring.dto.UserAccountDTO;

public interface UserAccountService {
    void regUser(UserAccountDTO userAccountDTO);
    UserAccountDTO getUserByLogin(String login);
}

