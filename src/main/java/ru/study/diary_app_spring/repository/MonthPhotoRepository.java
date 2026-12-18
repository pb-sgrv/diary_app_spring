package ru.study.diary_app_spring.repository;

import org.springframework.data.repository.Repository;
import ru.study.diary_app_spring.domain.MonthPhoto;

import java.util.Optional;

public interface MonthPhotoRepository extends Repository<MonthPhoto, Long> {
    Optional<MonthPhoto> findByIdAndMonthEntry_User_Login(Long id, String login);
}
