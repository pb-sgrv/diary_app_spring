package ru.study.diary_app_spring.mapper;

import ru.study.diary_app_spring.domain.UserAccount;
import ru.study.diary_app_spring.dto.UserAccountDTO;

public class UserMapper {
    public static UserAccount map(UserAccountDTO userAccountDTO) {

        return new UserAccount(
                userAccountDTO.getLogin(),
                userAccountDTO.getPassword(),
                userAccountDTO.getFirstName(),
                userAccountDTO.getLastName(),
                userAccountDTO.getPatronymic(),
                userAccountDTO.getDateOfBirth()
        );
    }

    public static UserAccountDTO reverseMap(UserAccount userAccount) {
        UserAccountDTO userAccountDTO = new UserAccountDTO();
        userAccountDTO.setLogin(userAccount.getLogin());
        userAccountDTO.setFirstName(userAccount.getFirstName());
        userAccountDTO.setLastName(userAccount.getLastName());
        userAccountDTO.setPatronymic(userAccount.getPatronymic());
        userAccountDTO.setDateOfBirth(userAccount.getDateOfBirth());
        return userAccountDTO;
    }
}

