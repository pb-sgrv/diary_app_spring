package ru.study.diary_app_spring;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ru.study.diary_app_spring.controller.*;
import ru.study.diary_app_spring.domain.MonthPhoto;
import ru.study.diary_app_spring.repository.MonthPhotoRepository;
import ru.study.diary_app_spring.security.SecurityConfig;
import ru.study.diary_app_spring.service.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({RootController.class, PhotoController.class, MonthEntryController.class})
@Import(SecurityConfig.class)
class DiarySpringApplicationTests {
    @TempDir static Path directory;
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("app.upload.dir", directory::toString);
    }

    @Autowired MockMvc mvc;
    @MockitoBean MonthPhotoRepository photos;
    @MockitoBean MonthEntryService entries;
    @MockitoBean JwtService jwt;
    @MockitoBean BlacklistedTokenService blacklist;
    @MockitoBean org.springframework.security.core.userdetails.UserDetailsService users;

    @Test
    void loginPageIsPackagedAndAnonymousPhotosAreBlocked() throws Exception {
        mvc.perform(get("/public_html/login.html")).andExpect(status().isOk());
        mvc.perform(get("/uploads/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/uploads/old/2026-05/test.jpg")).andExpect(status().isUnauthorized());
        verifyNoInteractions(photos);
    }

    @Test
    @WithMockUser("alice")
    void onlyOwnersPhotoCanBeRead() throws Exception {
        Files.writeString(directory.resolve("test.jpg"), "sample");
        MonthPhoto photo = new MonthPhoto();
        photo.setFilePath("test.jpg");
        when(photos.findByIdAndMonthEntry_User_Login(1L, "alice")).thenReturn(Optional.of(photo));
        mvc.perform(get("/uploads/1")).andExpect(status().isOk()).andExpect(content().string("sample"));
        mvc.perform(get("/uploads/2")).andExpect(status().isNotFound());
        verify(photos).findByIdAndMonthEntry_User_Login(2L, "alice");
    }

    @Test
    @WithMockUser("alice")
    void deleteRequiresMatchingCookieAndHeader() throws Exception {
        String url = "/month-entry/delete?month=2026-05";
        mvc.perform(delete(url)).andExpect(status().isForbidden());
        verifyNoInteractions(entries);
        var response = mvc.perform(get("/csrf")).andExpect(status().isOk()).andReturn().getResponse();
        Cookie cookie = response.getCookie("XSRF-TOKEN");
        var token = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response.getContentAsString());
        mvc.perform(delete(url).cookie(cookie).header(token.get("headerName").asText(), token.get("token").asText()))
                .andExpect(status().isOk());
        verify(entries).deleteMonth("alice", java.time.YearMonth.of(2026, 5));
    }
}
