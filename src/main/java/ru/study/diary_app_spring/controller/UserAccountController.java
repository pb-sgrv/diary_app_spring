package ru.study.diary_app_spring.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.study.diary_app_spring.customHandlers.ApiResponse;
import ru.study.diary_app_spring.dto.UserAccountDTO;
import ru.study.diary_app_spring.service.UserAccountService;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserAccountController {
    private final UserAccountService userAccountService;
    private final PasswordEncoder passwordEncoder;

    // Регистрация юзера
    @PostMapping("/regUser")
    public ResponseEntity<ApiResponse> regUser(@RequestBody UserAccountDTO userAccountDTO) {
        userAccountDTO.setPassword(passwordEncoder.encode(userAccountDTO.getPassword()));
        userAccountService.regUser(userAccountDTO);
        ApiResponse response = new ApiResponse("User successfully registered!", HttpStatus.CREATED.value());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Получение информации текущего пользователя
    @GetMapping("/getUserInfo")
    public UserAccountDTO getUser(@AuthenticationPrincipal UserDetails userDetails) {
        return userAccountService.getUserByLogin(userDetails.getUsername());
    }
}
