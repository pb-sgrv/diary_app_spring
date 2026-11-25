package ru.study.diary_app_spring.service;

import java.time.Instant;

public interface BlacklistedTokenService {
    void blacklistToken(String token, Instant expiryDate);

    boolean isBlacklisted(String token);

    void cleanExpired();
}
