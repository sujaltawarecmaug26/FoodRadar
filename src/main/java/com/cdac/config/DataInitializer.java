package com.cdac.config;

import com.cdac.entities.Role;
import com.cdac.service.PasswordRules;
import com.cdac.service.InputRules;
import java.util.Locale;
import com.cdac.entities.User;
import com.cdac.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedAdmin(UserRepository users, PasswordEncoder encoder,
            @Value("${app.bootstrap-admin.name:}") String name,
            @Value("${app.bootstrap-admin.email:}") String email,
            @Value("${app.bootstrap-admin.password:}") String password) {
        return args -> {
            String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
            if (normalizedEmail.isEmpty()) return;
            var existing = users.findByEmailIgnoreCase(normalizedEmail);
            if (existing.isPresent()) {
                if (existing.get().getRole() != Role.ADMIN) {
                    throw new IllegalStateException("ADMIN_EMAIL already belongs to a regular account. Choose another address.");
                }
                return;
            }
            String displayName = StringUtils.hasText(name) ? InputRules.normalize(name) : "FoodRadar Admin";
            if (!InputRules.validName(displayName) || !InputRules.validLoginEmail(normalizedEmail)) {
                throw new IllegalStateException("Check the administrator name and email format.");
            }
            if (!PasswordRules.valid(password)) {
                throw new IllegalStateException("ADMIN_PASSWORD: " + PasswordRules.MESSAGE);
            }
            User admin = new User();
            admin.setName(displayName);
            admin.setEmail(normalizedEmail);
            admin.setPasswordHash(encoder.encode(password));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            users.save(admin);
        };
    }
}
