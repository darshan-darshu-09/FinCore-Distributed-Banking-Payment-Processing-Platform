package com.fincore.auth.config;

import com.fincore.auth.entity.Role;
import com.fincore.auth.entity.UserCredential;
import com.fincore.auth.repository.UserCredentialRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserCredentialRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserCredentialRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedIfMissing("FinCore Admin", "admin@fincore.com", "admin123", Role.ADMIN);
        seedIfMissing("Arjun Mehta", "arjun@fincore.com", "password123", Role.CUSTOMER);
        seedIfMissing("Priya Sharma", "priya@fincore.com", "password123", Role.CUSTOMER);
    }

    private void seedIfMissing(String fullName, String email, String rawPassword, Role role) {
        if (!repository.existsByEmail(email)) {
            repository.save(new UserCredential(fullName, email, passwordEncoder.encode(rawPassword), role));
        }
    }
}