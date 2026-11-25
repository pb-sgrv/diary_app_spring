package ru.study.diary_app_spring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.study.diary_app_spring.domain.RefreshToken;
import ru.study.diary_app_spring.domain.UserAccount;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByToken(String token);
    void deleteAllByUser(UserAccount user);
}
