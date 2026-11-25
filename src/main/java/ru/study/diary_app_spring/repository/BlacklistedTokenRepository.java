package ru.study.diary_app_spring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.study.diary_app_spring.domain.BlacklistedToken;

import java.time.Instant;
import java.util.Optional;

public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, Long> {
    Optional<BlacklistedToken> findByToken(String token);
    void deleteAllByExpireDateBefore(Instant now);
}

