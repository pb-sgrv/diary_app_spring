package ru.study.diary_app_spring.integration.googlebooks;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.dto.MonthBookDTO;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OpenLibraryService {

    private final OpenLibraryClient booksClient;

    public List<MonthBookDTO> searchBooksForMonth(String query) {
        OpenLibrarySearchResponse response = booksClient.searchBooks(query);

        if (response == null || response.getDocs() == null) {
            return Collections.emptyList();
        }

        System.out.println(response.getDocs());
        return response.getDocs()
                .stream()
                .filter(item -> item.getTitle() != null)
                .filter(item -> !item.getTitle().isBlank())
                .map(item -> new MonthBookDTO(
                        item.getKey(),
                        item.getTitle(),
                        item.getCoverUrl(),
                        item.getAuthorNames() != null
                                && !item.getAuthorNames().isEmpty()
                                ? String.join(", ", item.getAuthorNames())
                                : null,
                        item.getPageCount(),
                        item.getPublisher() != null
                                && !item.getPublisher().isEmpty()
                                ? item.getPublisher().getFirst()
                                : null
        )).toList();

    }
}