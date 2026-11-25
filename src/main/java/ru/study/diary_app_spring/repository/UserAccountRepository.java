package ru.study.diary_app_spring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.study.diary_app_spring.domain.UserAccount;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByLogin(String userLogin);
}
