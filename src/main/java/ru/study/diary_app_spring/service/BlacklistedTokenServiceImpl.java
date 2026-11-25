package ru.study.diary_app_spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.domain.BlacklistedToken;
import ru.study.diary_app_spring.repository.BlacklistedTokenRepository;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BlacklistedTokenServiceImpl implements BlacklistedTokenService{

    private final BlacklistedTokenRepository repository;

    public void blacklistToken(String token, Instant expiryDate) {
        BlacklistedToken blacklistedToken = new BlacklistedToken();
        blacklistedToken.setToken(token);
        blacklistedToken.setExpireDate(expiryDate);
        repository.save(blacklistedToken);
    }

    public boolean isBlacklisted(String token) {
        return repository.findByToken(token)
                .map(t -> t.getExpireDate().isAfter(Instant.now()))
                .orElse(false);
    }

    // Очистка устаревших токенов
    @Scheduled(fixedDelay = 3600000) // раз в час
    public void cleanExpired() {
        repository.deleteAllByExpireDateBefore(Instant.now());
    }
}
