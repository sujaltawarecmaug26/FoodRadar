package com.cdac.service;

import com.cdac.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public CustomUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountPrincipal loadUserByUsername(String email) {
        var user = users.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));
        return new AccountPrincipal(user);
    }

    public static class AccountPrincipal extends User {
        private final String accountVersion;
        private final String displayName;

        AccountPrincipal(com.cdac.entities.User user) {
            super(user.getEmail(), user.getPasswordHash(), user.isActive(), true, true, true,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
            accountVersion = user.getId() + ":" + user.getUpdatedAt();
            displayName = user.getName();
        }

        public String getAccountVersion() { return accountVersion; }
        public String getDisplayName() { return displayName; }
    }
}
