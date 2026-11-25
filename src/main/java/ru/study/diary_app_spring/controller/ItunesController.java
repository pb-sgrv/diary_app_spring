package ru.study.diary_app_spring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.study.diary_app_spring.domain.MonthSong;
import ru.study.diary_app_spring.dto.MonthSongDTO;
import ru.study.diary_app_spring.integration.itunes.ItunesService;

import java.util.List;

@RestController
@RequestMapping("/itunes")
@RequiredArgsConstructor
public class ItunesController {

    private final ItunesService itunesService;

    @GetMapping("/search")
    public ResponseEntity<List<MonthSongDTO>> searchTracks(@RequestParam String query) {
        List<MonthSongDTO> monthSongs = itunesService.searchTracksForMonth(query);
        return ResponseEntity.ok(monthSongs);
    }
}