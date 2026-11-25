package ru.study.diary_app_spring.service;

import ru.study.diary_app_spring.domain.RefreshToken;
import ru.study.diary_app_spring.domain.UserAccount;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(UserAccount user);

    boolean isValid(String token);

    UserAccount getUserFromToken(String token);

    void deleteToken(String token);

    void deleteAllUserTokens(UserAccount user);
}
