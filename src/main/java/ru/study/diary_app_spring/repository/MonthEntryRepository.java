package ru.study.diary_app_spring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.study.diary_app_spring.domain.MonthEntry;
import ru.study.diary_app_spring.domain.UserAccount;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface MonthEntryRepository extends JpaRepository<MonthEntry, Long> {
    Optional<MonthEntry> findByUser_LoginAndMonth(String login, YearMonth month);
    List<MonthEntry> findAllByUserOrderByMonthDesc(UserAccount user);
    List<MonthEntry> findByUser_Login(String login);
}
