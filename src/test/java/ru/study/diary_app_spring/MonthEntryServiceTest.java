package ru.study.diary_app_spring;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ru.study.diary_app_spring.domain.MonthEntry;
import ru.study.diary_app_spring.domain.UserAccount;
import ru.study.diary_app_spring.dto.MonthEntryDTO;
import ru.study.diary_app_spring.repository.MonthEntryRepository;
import ru.study.diary_app_spring.repository.UserAccountRepository;
import ru.study.diary_app_spring.service.MonthEntryServiceImpl;

import java.time.YearMonth;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MonthEntryServiceTest {
    private final UserAccountRepository users = mock(UserAccountRepository.class);
    private final MonthEntryRepository entries = mock(MonthEntryRepository.class);
    private final MonthEntryServiceImpl service = new MonthEntryServiceImpl(users, entries, mock(), mock());
    private final YearMonth month = YearMonth.of(2026, 5);

    @Test
    void createThenEditReusesOwnersEntry() {
        UserAccount owner = new UserAccount();
        when(users.findByLogin("alice")).thenReturn(Optional.of(owner));
        MonthEntryDTO input = new MonthEntryDTO();
        input.setMonth(month);
        input.setThoughts("First draft");
        service.createOrUpdateMonth("alice", input, null);
        var captured = ArgumentCaptor.forClass(MonthEntry.class);
        verify(entries).save(captured.capture());
        MonthEntry saved = captured.getValue();
        assertSame(owner, saved.getUser());
        assertEquals(month, saved.getMonth());
        assertEquals("First draft", saved.getThoughts());

        MonthEntry existing = new MonthEntry();
        existing.setUser(owner);
        existing.setMonth(month);
        when(entries.findByUser_LoginAndMonth("alice", month)).thenReturn(Optional.of(existing));
        input.setThoughts("New draft");
        service.createOrUpdateMonth("alice", input, null);
        verify(entries).save(same(existing));
        assertEquals("New draft", service.getMonth("alice", month).getThoughts());
    }

    @Test
    void deletingOneUsersMonthCannotDeleteAnothers() {
        MonthEntry entry = new MonthEntry();
        when(entries.findByUser_LoginAndMonth("alice", month)).thenReturn(Optional.of(entry));
        assertThrows(NoSuchElementException.class, () -> service.deleteMonth("bob", month));
        verify(entries, never()).delete(any(MonthEntry.class));
        service.deleteMonth("alice", month);
        verify(entries).delete(entry);
    }
}
