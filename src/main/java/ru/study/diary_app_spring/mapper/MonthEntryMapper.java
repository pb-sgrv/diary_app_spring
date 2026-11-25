package ru.study.diary_app_spring.mapper;

import ru.study.diary_app_spring.domain.*;
import ru.study.diary_app_spring.dto.*;

import java.util.List;

public class MonthEntryMapper {

    public static MonthEntryDTO toDTO(MonthEntry entry) {
        MonthEntryDTO dto = new MonthEntryDTO();
        dto.setMonth(entry.getMonth());
        dto.setThoughts(entry.getThoughts());
        dto.setMoodRating(entry.getMoodRating());

        dto.setMovies(entry.getMovies().stream()
                .map(m -> new MonthMovieDTO(
                        m.getExternalId(),
                        m.getTitle(),
                        m.getPosterUrl(),
                        m.getReleaseYear(),
                        m.getDirector()))
                .toList());

        dto.setSeries(entry.getSeries().stream()
                .map(m -> new MonthSeriesDTO(
                        m.getExternalId(),
                        m.getTitle(),
                        m.getPosterUrl(),
                        m.getCreator()))
                .toList());

        dto.setSongs(entry.getSongs().stream()
                .map(m -> new MonthSongDTO(
                        m.getExternalId(),
                        m.getTitle(),
                        m.getCoverUrl(),
                        m.getArtist(),
                        m.getAlbum(),
                        m.getPreviewUrl()))
                .toList());

        dto.setBooks(entry.getBooks().stream()
                .map(m -> new MonthBookDTO(
                        m.getExternalId(),
                        m.getTitle(),
                        m.getCoverUrl(),
                        m.getAuthor(),
                        m.getPages(),
                        m.getPublisher()))
                .toList());

        dto.setGames(entry.getGames().stream()
                .map(m -> new MonthGameDTO(
                        m.getExternalId(),
                        m.getTitle(),
                        m.getCoverUrl(),
                        m.getPlatform(),
                        m.getGenre(),
                        m.getReleaseYear(),
                        m.getRating()))
                .toList());

        dto.setPhotos(entry.getPhotos().stream()
                .map(p -> new MonthPhotoDTO(p.getId(), toPublicPhotoPath(p.getFilePath()), p.getDescription()))
                .toList());

        dto.setPlaces(entry.getPlaces().stream()
                .map(p -> new MonthPlaceDTO(
                        p.getName(),
                        p.getLocationText(),
                        p.getVisitDate(),
                        p.getCategory(),
                        p.getMapUrl(),
                        p.getLatitude(),
                        p.getLongitude(),
                        p.getNotes()))
                .toList());

        return dto;
    }

    public static MonthEntry toEntity(MonthEntryDTO dto) {
        MonthEntry entry = new MonthEntry();
        entry.setMonth(dto.getMonth());
        entry.setThoughts(dto.getThoughts());
        entry.setMoodRating(dto.getMoodRating());

        // Movies
        entry.setMovies(dto.getMovies().stream()
                .map(m -> {
                    MonthMovie movie = new MonthMovie();
                    movie.setExternalId(m.getExternalId());
                    movie.setTitle(m.getTitle());
                    movie.setPosterUrl(m.getPosterUrl());
                    movie.setReleaseYear(m.getReleaseYear());
                    movie.setDirector(m.getDirector());
                    movie.setMonthEntry(entry);
                    return movie;
                })
                .toList());

        // Books
        entry.setBooks(dto.getBooks().stream()
                .map(b -> {
                    MonthBook book = new MonthBook();
                    book.setExternalId(b.getExternalId());
                    book.setTitle(b.getTitle());
                    book.setCoverUrl(b.getCoverUrl());
                    book.setAuthor(b.getAuthor());
                    book.setPages(b.getPages());
                    book.setPublisher(b.getPublisher());
                    book.setMonthEntry(entry);
                    return book;
                })
                .toList());

        // Songs
        entry.setSongs(dto.getSongs().stream()
                .map(s -> {
                    MonthSong song = new MonthSong();
                    song.setExternalId(s.getExternalId());
                    song.setTitle(s.getTitle());
                    song.setCoverUrl(s.getCoverUrl());
                    song.setArtist(s.getArtist());
                    song.setAlbum(s.getAlbum());
                    song.setPreviewUrl(s.getPreviewUrl());
                    song.setMonthEntry(entry);
                    return song;
                })
                .toList());

        // Photos
        entry.setPhotos(dto.getPhotos().stream()
                .map(p -> {
                    MonthPhoto photo = new MonthPhoto();
                    photo.setId(p.getId());
                    photo.setFilePath(p.getFilePath());
                    photo.setDescription(p.getDescription());
                    photo.setMonthEntry(entry);
                    return photo;
                })
                .toList());

        // Places
        entry.setPlaces(dto.getPlaces().stream()
                .map(p -> {
                    MonthPlace place = new MonthPlace();
                    place.setName(p.getName());
                    place.setLocationText(p.getLocationText());
                    place.setVisitDate(p.getVisitDate());
                    place.setCategory(p.getCategory());
                    place.setMapUrl(p.getMapUrl());
                    place.setLatitude(p.getLatitude());
                    place.setLongitude(p.getLongitude());
                    place.setNotes(p.getNotes());
                    place.setMonthEntry(entry);
                    return place;
                })
                .toList());

        // Series
        entry.setSeries(dto.getSeries().stream()
                .map(s -> {
                    MonthSeries series = new MonthSeries();
                    series.setExternalId(s.getExternalId());
                    series.setTitle(s.getTitle());
                    series.setPosterUrl(s.getPosterUrl());
                    series.setCreator(s.getCreator());
                    series.setMonthEntry(entry);
                    return series;
                })
                .toList());

        // Games
        entry.setGames(dto.getGames().stream()
                .map(g -> {
                    MonthGame game = new MonthGame();
                    game.setExternalId(g.getExternalId());
                    game.setTitle(g.getTitle());
                    game.setCoverUrl(g.getCoverUrl());
                    game.setPlatform(g.getPlatform());
                    game.setGenre(g.getGenre());
                    game.setReleaseYear(g.getReleaseYear());
                    game.setRating(g.getRating());
                    game.setMonthEntry(entry);
                    return game;
                })
                .toList());

        return entry;
    }

    private static String toPublicPhotoPath(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            return storedPath;
        }

        if (storedPath.startsWith("/uploads/")) {
            return storedPath;
        }

        String normalizedPath = storedPath.startsWith("/") ? storedPath.substring(1) : storedPath;
        return "/uploads/" + normalizedPath;
    }

    public static List<MonthSongDTO> songsToDTO(List<MonthSong> songs) {
        return songs.stream()
                .map(m -> new MonthSongDTO(
                        m.getExternalId(),
                        m.getTitle(),
                        m.getCoverUrl(),
                        m.getArtist(),
                        m.getAlbum(),
                        m.getPreviewUrl()))
                .toList();
    }
}
