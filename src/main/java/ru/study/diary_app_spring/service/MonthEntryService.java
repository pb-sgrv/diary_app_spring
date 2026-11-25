package ru.study.diary_app_spring.service;

import org.springframework.web.multipart.MultipartFile;
import ru.study.diary_app_spring.dto.LightMonthEntryDTO;
import ru.study.diary_app_spring.dto.MonthEntryDTO;

import java.time.YearMonth;
import java.util.List;

public interface MonthEntryService {
    List<LightMonthEntryDTO> getAllMonths(String login);

    MonthEntryDTO getMonth(String login, YearMonth month);

    void createOrUpdateMonth(String login, MonthEntryDTO dto, List<MultipartFile> photos);

    void deleteMonth(String login, YearMonth month);
}
