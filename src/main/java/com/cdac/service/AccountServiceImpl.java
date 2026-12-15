package com.cdac.service;

import org.springframework.dao.DataIntegrityViolationException;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cdac.dto.RegisterRequest;
import com.cdac.entities.Role;
import com.cdac.entities.User;
import com.cdac.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        if (!InputRules.validName(request.getName())) {
            throw new IllegalArgumentException(InputRules.NAME_ERROR);
        }
        if (!InputRules.validLoginEmail(request.getEmail())) {
            throw new IllegalArgumentException(InputRules.EMAIL_ERROR);
        }
        if (!PasswordRules.valid(request.getPassword())) {
            throw new IllegalArgumentException(PasswordRules.MESSAGE);
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        String email = request.getEmail().strip().toLowerCase(Locale.ROOT);
        if (userRepo.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(InputRules.DUPLICATE);
        }

        User user = new User();
        user.setName(InputRules.normalize(request.getName()));
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setActive(true);

        try {
            userRepo.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // The database uniqueness constraint handles simultaneous registrations.
            throw new IllegalArgumentException(InputRules.DUPLICATE, ex);
        }
    }
}
