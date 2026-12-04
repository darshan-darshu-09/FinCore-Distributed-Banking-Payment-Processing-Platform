package com.fincore.user.config;

import com.fincore.user.entity.CustomerProfile;
import com.fincore.user.repository.CustomerProfileRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CustomerProfileRepository repository;

    public DataSeeder(CustomerProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        seed(1L, "FinCore Admin", "admin@fincore.com", "+91-9000000001", "FinCore HQ, Bengaluru");
        seed(2L, "Arjun Mehta", "arjun@fincore.com", "+91-9876543210", "Indiranagar, Bengaluru");
        seed(3L, "Priya Sharma", "priya@fincore.com", "+91-9876543211", "Koramangala, Bengaluru");
    }

    private void seed(Long userId, String fullName, String email, String phone, String address) {
        if (!repository.existsByUserId(userId)) {
            repository.save(new CustomerProfile(userId, fullName, email, phone, address));
        }
    }
}