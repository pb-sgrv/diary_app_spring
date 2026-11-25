package ru.study.diary_app_spring.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.study.diary_app_spring.configuration.JwtConfigProperties;
import ru.study.diary_app_spring.dto.AuthRequest;
import ru.study.diary_app_spring.dto.AuthResponse;
import ru.study.diary_app_spring.dto.RefreshRequest;
import ru.study.diary_app_spring.dto.TokenPairRequest;
import ru.study.diary_app_spring.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    // CHANGED: имена cookie для access/refresh токенов
    private static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final String REFRESH_TOKEN_COOKIE = "refresh_token";

    private final AuthService authService;
    // CHANGED: нужен для корректного max-age cookie
    private final JwtConfigProperties jwtConfigProperties;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request,
                                   HttpServletRequest httpRequest,
                                   HttpServletResponse response) {
        // CHANGED: после логина кладем токены в HttpOnly cookie
        AuthResponse authResponse = authService.logIn(request);
        addAuthCookies(response, authResponse, httpRequest.isSecure());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest httpRequest,
                                     HttpServletResponse response,
                                     @RequestBody(required = false) @Valid RefreshRequest request) {
        // CHANGED: сначала читаем refresh token из cookie, body оставляем как fallback
        String refreshToken = getCookieValue(httpRequest, REFRESH_TOKEN_COOKIE);
        if (!StringUtils.hasText(refreshToken) && request != null) {
            refreshToken = request.getRefreshToken();
        }

        RefreshRequest refreshRequest = new RefreshRequest();
        refreshRequest.setRefreshToken(refreshToken);
        AuthResponse authResponse = authService.refresh(refreshRequest);
        addAuthCookies(response, authResponse, httpRequest.isSecure());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest httpRequest,
                                    HttpServletResponse response,
                                    @RequestBody(required = false) @Valid TokenPairRequest request) {
        // CHANGED: токены читаем из cookie, body оставляем как fallback для обратной совместимости
        String accessToken = getCookieValue(httpRequest, ACCESS_TOKEN_COOKIE);
        String refreshToken = getCookieValue(httpRequest, REFRESH_TOKEN_COOKIE);
        if (!StringUtils.hasText(accessToken) && request != null) {
            accessToken = request.getAccessToken();
        }
        if (!StringUtils.hasText(refreshToken) && request != null) {
            refreshToken = request.getRefreshToken();
        }

        TokenPairRequest tokenPairRequest = new TokenPairRequest();
        tokenPairRequest.setAccessToken(accessToken);
        tokenPairRequest.setRefreshToken(refreshToken);

        try {
            authService.logOut(tokenPairRequest);
        } finally {
            // CHANGED: на logout всегда очищаем auth cookie
            clearAuthCookies(response, httpRequest.isSecure());
        }
        return ResponseEntity.ok().build();
    }

    // CHANGED: централизованная установка auth-cookie
    private void addAuthCookies(HttpServletResponse response, AuthResponse authResponse, boolean secure) {
        long accessTokenMaxAge = Math.max(1L, jwtConfigProperties.getExpiration() / 1000L);
        long refreshTokenMaxAge = Math.max(1L, jwtConfigProperties.getRefresh().getExpiration() / 1000L);

        ResponseCookie accessCookie = buildCookie(ACCESS_TOKEN_COOKIE, authResponse.getAccessToken(), accessTokenMaxAge, secure);
        ResponseCookie refreshCookie = buildCookie(REFRESH_TOKEN_COOKIE, authResponse.getRefreshToken(), refreshTokenMaxAge, secure);
        response.addHeader("Set-Cookie", accessCookie.toString());
        response.addHeader("Set-Cookie", refreshCookie.toString());
    }

    // CHANGED: удаление cookie через maxAge=0
    private void clearAuthCookies(HttpServletResponse response, boolean secure) {
        ResponseCookie clearAccessCookie = buildCookie(ACCESS_TOKEN_COOKIE, "", 0, secure);
        ResponseCookie clearRefreshCookie = buildCookie(REFRESH_TOKEN_COOKIE, "", 0, secure);
        response.addHeader("Set-Cookie", clearAccessCookie.toString());
        response.addHeader("Set-Cookie", clearRefreshCookie.toString());
    }

    // CHANGED: cookie-фабрика с безопасными флагами
    private ResponseCookie buildCookie(String name, String value, long maxAgeSeconds, boolean secure) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAgeSeconds)
                .build();
    }

    // CHANGED: безопасное извлечение значения cookie по имени
    private String getCookieValue(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
