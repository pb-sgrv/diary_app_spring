package ru.study.diary_app_spring.service;

import ru.study.diary_app_spring.dto.AuthRequest;
import ru.study.diary_app_spring.dto.AuthResponse;
import ru.study.diary_app_spring.dto.RefreshRequest;
import ru.study.diary_app_spring.dto.TokenPairRequest;

public interface AuthService {
    AuthResponse logIn(AuthRequest request);
    AuthResponse refresh(RefreshRequest refreshRequest);
    void logOut(TokenPairRequest tokenPairRequest);
}

