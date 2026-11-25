package ru.study.diary_app_spring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.study.diary_app_spring.dto.MonthBookDTO;
import ru.study.diary_app_spring.integration.googlebooks.OpenLibraryService;

import java.util.List;

@RestController
@RequestMapping("/gbooks")
@RequiredArgsConstructor
public class OpenLibraryController {
    private final OpenLibraryService openLibraryService;

    @GetMapping("/search")
    public ResponseEntity<List<MonthBookDTO>> searchMovies(@RequestParam String query) {
        List<MonthBookDTO> books = openLibraryService.searchBooksForMonth(query);
        return ResponseEntity.ok(books);
    }
}
