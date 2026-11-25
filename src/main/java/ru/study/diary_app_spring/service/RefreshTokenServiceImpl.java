package ru.study.diary_app_spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.study.diary_app_spring.configuration.JwtConfigProperties;
import ru.study.diary_app_spring.domain.RefreshToken;
import ru.study.diary_app_spring.domain.UserAccount;
import ru.study.diary_app_spring.repository.RefreshTokenRepository;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService{

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtConfigProperties jwtConfigProperties;

    @Override
    public RefreshToken createRefreshToken(UserAccount user) {
        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(Instant.now().plusMillis(jwtConfigProperties.getRefresh().getExpiration()));
        return refreshTokenRepository.save(token);
    }

    @Override
    public boolean isValid(String token) {
        return refreshTokenRepository.findByToken(token)
                .map(t -> {
                    boolean notExpired = t.getExpiryDate().isAfter(Instant.now());
                    // CHANGED: просроченный refresh сразу удаляем, чтобы не копились "мертвые" токены
                    if (!notExpired) {
                        refreshTokenRepository.delete(t);
                    }
                    return notExpired;
                })
                .orElse(false);
    }

    @Override
    public UserAccount getUserFromToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .map(RefreshToken::getUser)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));
    }

    @Transactional
    @Override
    public void deleteToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }

    @Transactional
    @Override
    public void deleteAllUserTokens(UserAccount user) {
        // CHANGED: единая активная refresh-сессия на пользователя (не копим старые токены)
        refreshTokenRepository.deleteAllByUser(user);
    }
}
