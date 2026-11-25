package ru.study.diary_app_spring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.study.diary_app_spring.dto.MonthGameDTO;
import ru.study.diary_app_spring.integration.rawg.RawgGamesService;

import java.util.List;

@RestController
@RequestMapping("/rawg")
@RequiredArgsConstructor
public class RawgController {
    private final RawgGamesService rawgGamesService;

    @GetMapping("/search")
    public ResponseEntity<List<MonthGameDTO>> searchGames(@RequestParam String query) {
        return ResponseEntity.ok(rawgGamesService.searchGamesForMonth(query));
    }
}
