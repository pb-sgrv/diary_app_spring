package ru.study.diary_app_spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.domain.RefreshToken;
import ru.study.diary_app_spring.domain.UserAccount;
import ru.study.diary_app_spring.dto.AuthRequest;
import ru.study.diary_app_spring.dto.AuthResponse;
import ru.study.diary_app_spring.dto.RefreshRequest;
import ru.study.diary_app_spring.dto.TokenPairRequest;
import ru.study.diary_app_spring.repository.UserAccountRepository;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final RefreshTokenService refreshTokenService;
    private final BlacklistedTokenService blacklistedTokenService;
    private final UserAccountRepository userAccountRepository;

    @Override
    public AuthResponse logIn(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getLogin(), request.getPassword())
        );
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String accessToken = jwtService.generateToken(userDetails);
        String username = authentication.getName();
        UserAccount userAccount = userAccountRepository
                .findByLogin(username)
                .orElseThrow(()-> new UsernameNotFoundException("User not found"));
        // CHANGED: перед выдачей нового refresh удаляем старые токены пользователя
        refreshTokenService.deleteAllUserTokens(userAccount);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userAccount);
        return new AuthResponse(accessToken, refreshToken.getToken());
    }

    @Override
    public AuthResponse refresh(RefreshRequest refreshRequest) {
        String refreshToken = refreshRequest.getRefreshToken();
        if (refreshToken == null) {
            throw new AuthenticationCredentialsNotFoundException("Refresh token required");
        }
        if(!refreshTokenService.isValid(refreshToken)) {
            throw new AuthorizationDeniedException("Invalid or expired refresh token");
        }
        UserAccount userAccount = refreshTokenService.getUserFromToken(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(userAccount.getLogin());
        String accessToken = jwtService.generateToken(userDetails);
        refreshTokenService.deleteToken(refreshToken);
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(userAccount);
        return new AuthResponse(accessToken, newRefreshToken.getToken());
    }

    @Override
    public void logOut(TokenPairRequest tokenPairRequest) {
        String refreshToken = tokenPairRequest.getRefreshToken();
        String accessToken = tokenPairRequest.getAccessToken();
        // CHANGED: logout делаем идемпотентным и tolerant к отсутствующему/просроченному refresh token
        if (accessToken != null && !blacklistedTokenService.isBlacklisted(accessToken)) {
            try {
                Instant expiry = jwtService.extractExpiration(accessToken).toInstant();
                blacklistedTokenService.blacklistToken(accessToken, expiry);
            } catch (Exception ignored) {
                // access уже мёртв
            }
        }

        if (refreshToken == null) {
            return;
        }
        // CHANGED: удаляем refresh по факту наличия, а не только если он валидный.
        // Так не остаются просроченные токены в базе после logout.
        refreshTokenService.deleteToken(refreshToken);
    }
}
