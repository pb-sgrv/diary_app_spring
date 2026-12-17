package ru.study.diary_app_spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.study.diary_app_spring.domain.MonthEntry;
import ru.study.diary_app_spring.domain.MonthPhoto;
import ru.study.diary_app_spring.domain.UserAccount;
import ru.study.diary_app_spring.dto.LightMonthEntryDTO;
import ru.study.diary_app_spring.dto.MonthEntryDTO;
import ru.study.diary_app_spring.dto.MonthPhotoDTO;
import ru.study.diary_app_spring.dto.MonthSongDTO;
import ru.study.diary_app_spring.integration.rawg.RawgGamesService;
import ru.study.diary_app_spring.integration.tmdb.TmdbSeriesService;
import ru.study.diary_app_spring.mapper.MonthEntryMapper;
import ru.study.diary_app_spring.repository.MonthEntryRepository;
import ru.study.diary_app_spring.repository.UserAccountRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MonthEntryServiceImpl implements MonthEntryService{

    private final UserAccountRepository userAccountRepository;
    private final MonthEntryRepository monthEntryRepository;
    private final RawgGamesService rawgGamesService;
    private final TmdbSeriesService tmdbSeriesService;

    @Value("${app.upload.dir}")
    private String baseDir;

    @Override
    public List<LightMonthEntryDTO> getAllMonths(String login) {
        return monthEntryRepository.findByUser_Login(login).stream()
                .map(month -> new LightMonthEntryDTO(
                        month.getMonth(),
                        month.getThoughts(),
                        month.getMoodRating(),
                        MonthEntryMapper.songsToDTO(month.getSongs())))
                .toList();
    }

    @Override
    public MonthEntryDTO getMonth(String login, YearMonth month) {
        return MonthEntryMapper.toDTO(monthEntryRepository.findByUser_LoginAndMonth(login, month)
                .orElseThrow(() -> new NoSuchElementException("Month not found")));
    }

    @Override
    @Transactional
    public void deleteMonth(String login, YearMonth month) {
        MonthEntry foundMonth = monthEntryRepository
                .findByUser_LoginAndMonth(login, month)
                .orElseThrow(() -> new NoSuchElementException("Month not found"));
        // CHANGED: удаляем файлы фото вместе с записью месяца, чтобы не копился мусор на диске.
        deleteAllEntryPhotosFromDisk(foundMonth);
        monthEntryRepository.delete(foundMonth);
    }

    @Override
    @Transactional
    public void createOrUpdateMonth(String login, MonthEntryDTO dto, List<MultipartFile> photos) {
        UserAccount userAccount = userAccountRepository
                .findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Login not found"));
        Optional<MonthEntry> entryExistsOpt = monthEntryRepository
                .findByUser_LoginAndMonth(login, dto.getMonth());

        List<MonthPhoto> uploadedPhotos = buildUploadedPhotos(login, dto.getMonth(), photos, dto.getPhotos());
        MonthEntry newMonthEntryData = MonthEntryMapper.toEntity(dto);
        if (entryExistsOpt.isPresent()) {
            MonthEntry currentMonthEntry = entryExistsOpt.get();
            currentMonthEntry.setThoughts(newMonthEntryData.getThoughts());
            currentMonthEntry.setMoodRating(newMonthEntryData.getMoodRating());

            currentMonthEntry.getBooks().clear();
            currentMonthEntry.getGames().clear();
            currentMonthEntry.getMovies().clear();
            currentMonthEntry.getPlaces().clear();
            currentMonthEntry.getSeries().clear();
            currentMonthEntry.getSongs().clear();

            newMonthEntryData.getBooks().forEach(b -> {
                b.setMonthEntry(currentMonthEntry);
                currentMonthEntry.getBooks().add(b);
            });
            newMonthEntryData.getGames().forEach(g -> {
                g.setMonthEntry(currentMonthEntry);
                currentMonthEntry.getGames().add(g);
            });
            newMonthEntryData.getMovies().forEach(m -> {
                m.setMonthEntry(currentMonthEntry);
                currentMonthEntry.getMovies().add(m);
            });
            newMonthEntryData.getPlaces().forEach(pl -> {
                pl.setMonthEntry(currentMonthEntry);
                currentMonthEntry.getPlaces().add(pl);
            });
            newMonthEntryData.getSeries().forEach(se -> {
                se.setMonthEntry(currentMonthEntry);
                currentMonthEntry.getSeries().add(se);
            });
            newMonthEntryData.getSongs().forEach(so -> {
                so.setMonthEntry(currentMonthEntry);
                currentMonthEntry.getSongs().add(so);
            });

            // CHANGED: фото синхронизируем "мягко" как часть общей записи месяца:
            // сохраняем выбранные существующие + добавляем только новые upload-файлы.
            syncPhotosForUpdate(currentMonthEntry, dto.getPhotos(), uploadedPhotos);

            for (MonthPhoto monthPhoto : uploadedPhotos) {
                monthPhoto.setMonthEntry(currentMonthEntry);
            }
            monthEntryRepository.save(currentMonthEntry);

        } else {
            newMonthEntryData.setUser(userAccount);
            for (MonthPhoto monthPhoto : uploadedPhotos) {
                monthPhoto.setMonthEntry(newMonthEntryData);
            }
            newMonthEntryData.setPhotos(uploadedPhotos);
            monthEntryRepository.save(newMonthEntryData);
        }
    }
    public String savePhoto(String login, YearMonth month, MultipartFile file) throws IOException {
        String safeLogin = login.toLowerCase().replaceAll("[^a-z0-9]", "_");
        String monthDir = month.toString(); // YYYY-MM
        Path uploadPath = Paths.get(baseDir, safeLogin, monthDir);
        Files.createDirectories(uploadPath);
        String originalName = file.getOriginalFilename();
        String extension = originalName == null ? "" :
                originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!Set.of("jpg", "jpeg", "png", "gif", "webp", "avif", "heic").contains(extension)) {
            throw new IllegalArgumentException("Unsupported photo format");
        }
        String fileName = UUID.randomUUID() + "." + extension;
        Path fullPath = uploadPath.resolve(fileName);
        try (var input = file.getInputStream()) {
            Files.copy(input, fullPath);
        }
        // возвращаем путь, который можно хранить в БД
        return safeLogin + "/" + monthDir + "/" + fileName;
    }

    private List<MonthPhoto> buildUploadedPhotos(
            String login,
            YearMonth month,
            List<MultipartFile> photos,
            List<MonthPhotoDTO> requestedPhotos
    ) {
        List<MonthPhoto> uploadedPhotos = new ArrayList<>();
        if (photos == null || photos.isEmpty()) {
            return uploadedPhotos;
        }

        Iterator<String> newPhotoDescriptions = extractNewPhotoDescriptions(requestedPhotos).iterator();

        for (MultipartFile photo : photos) {
            if (photo == null || photo.isEmpty()) {
                continue;
            }

            try {
                String pathToPhoto = savePhoto(login, month, photo);
                MonthPhoto monthPhoto = new MonthPhoto();
                monthPhoto.setFilePath(pathToPhoto);
                if (newPhotoDescriptions.hasNext()) {
                    monthPhoto.setDescription(newPhotoDescriptions.next());
                }
                uploadedPhotos.add(monthPhoto);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return uploadedPhotos;
    }

    private List<String> extractNewPhotoDescriptions(List<MonthPhotoDTO> requestedPhotos) {
        if (requestedPhotos == null || requestedPhotos.isEmpty()) {
            return List.of();
        }

        return requestedPhotos.stream()
                .filter(photo -> photo.getId() == null)
                .map(photo -> photo.getDescription() == null ? "" : photo.getDescription())
                .toList();
    }

    private void syncPhotosForUpdate(
            MonthEntry currentMonthEntry,
            List<MonthPhotoDTO> requestedPhotos,
            List<MonthPhoto> uploadedPhotos
    ) {
        List<MonthPhotoDTO> safeRequestedPhotos = requestedPhotos == null ? List.of() : requestedPhotos;

        Map<Long, MonthPhoto> currentPhotosById = new HashMap<>();
        for (MonthPhoto currentPhoto : currentMonthEntry.getPhotos()) {
            if (currentPhoto.getId() != null) {
                currentPhotosById.put(currentPhoto.getId(), currentPhoto);
            }
        }

        Set<Long> retainedIds = new HashSet<>();
        for (MonthPhotoDTO requestedPhoto : safeRequestedPhotos) {
            Long requestedId = requestedPhoto.getId();
            if (requestedId == null) {
                continue;
            }

            MonthPhoto existingPhoto = currentPhotosById.get(requestedId);
            if (existingPhoto == null) {
                continue;
            }

            existingPhoto.setDescription(requestedPhoto.getDescription());
            retainedIds.add(requestedId);
        }

        List<String> pathsToDelete = currentMonthEntry.getPhotos().stream()
                .filter(photo -> photo.getId() == null || !retainedIds.contains(photo.getId()))
                .map(MonthPhoto::getFilePath)
                .filter(Objects::nonNull)
                .toList();

        currentMonthEntry.getPhotos().removeIf(photo -> photo.getId() == null || !retainedIds.contains(photo.getId()));

        for (MonthPhoto uploadedPhoto : uploadedPhotos) {
            uploadedPhoto.setMonthEntry(currentMonthEntry);
            currentMonthEntry.getPhotos().add(uploadedPhoto);
        }

        for (String pathToDelete : pathsToDelete) {
            deleteStoredPhoto(pathToDelete);
        }
    }

    private void deleteAllEntryPhotosFromDisk(MonthEntry monthEntry) {
        if (monthEntry.getPhotos() == null || monthEntry.getPhotos().isEmpty()) {
            return;
        }

        for (MonthPhoto photo : monthEntry.getPhotos()) {
            if (photo.getFilePath() != null) {
                deleteStoredPhoto(photo.getFilePath());
            }
        }
    }

    private void deleteStoredPhoto(String relativeFilePath) {
        try {
            Path normalizedBasePath = Paths.get(baseDir).toAbsolutePath().normalize();
            Path absolutePhotoPath = normalizedBasePath.resolve(relativeFilePath).normalize();

            if (!absolutePhotoPath.startsWith(normalizedBasePath)) {
                return;
            }

            Files.deleteIfExists(absolutePhotoPath);
        } catch (IOException ignored) {
            // CHANGED: отказ удаления файла не должен ломать сохранение/удаление записи.
        }
    }
}
