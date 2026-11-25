package ru.study.diary_app_spring.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.study.diary_app_spring.domain.UserAccount;
import ru.study.diary_app_spring.repository.UserAccountRepository;

@RequiredArgsConstructor
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount currentUserAccount = userAccountRepository.findByLogin(username)
                .orElseThrow(()->new UsernameNotFoundException("User not found!"));
        return User.builder()
                .username(currentUserAccount.getLogin())
                .password(currentUserAccount.getPassword())
                .authorities(new SimpleGrantedAuthority(currentUserAccount.getRole().name()))
                .build();
    }
}
