package ru.study.diary_app_spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.domain.Role;
import ru.study.diary_app_spring.domain.UserAccount;
import ru.study.diary_app_spring.dto.UserAccountDTO;
import ru.study.diary_app_spring.mapper.UserMapper;
import ru.study.diary_app_spring.repository.UserAccountRepository;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserAccountServiceImpl implements UserAccountService{
    private final UserAccountRepository userAccountRepository;

    @Override
    public void regUser(UserAccountDTO userAccountDTO) {
        UserAccount currentUserAccount = UserMapper.map(userAccountDTO);
        currentUserAccount.setRole(Role.ROLE_USER);
        userAccountRepository.save(currentUserAccount);
    }

    @Override
    public UserAccountDTO getUserByLogin(String login) {
        UserAccount userAccount = userAccountRepository.findByLogin(login)
            .orElseThrow(() -> new NoSuchElementException("Login not found!"));
        return UserMapper.reverseMap(userAccount);
    }
}
