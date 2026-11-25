package ru.study.diary_app_spring.integration.itunes;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.dto.MonthSongDTO;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ItunesService {

    private final ItunesClient itunesClient;

    public List<MonthSongDTO> searchTracksForMonth(String query) {
        ItunesSearchResponse response = itunesClient.searchTracks(query);

        if (response == null || response.getResults() == null) {
            return Collections.emptyList();
        }

        return response.getResults().stream().map(track -> {
            MonthSongDTO song = new MonthSongDTO();
            song.setExternalId(track.getTrackName() + "-" + track.getArtistName() + "-" + track.getCollectionName());
            song.setTitle(track.getTrackName());
            song.setArtist(track.getArtistName());
            song.setAlbum(track.getCollectionName());
            song.setCoverUrl(track.getArtworkUrl100());
            song.setPreviewUrl(track.getPreviewUrl());
            return song;
        }).toList();
    }
}
