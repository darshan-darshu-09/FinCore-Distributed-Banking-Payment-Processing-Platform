package com.fincore.account.config;

import com.fincore.account.entity.AccountType;
import com.fincore.account.entity.BankAccount;
import com.fincore.account.repository.BankAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    private final BankAccountRepository repository;

    public DataSeeder(BankAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        seed("FIN1000000001", 2L, AccountType.SAVINGS, new BigDecimal("75000.00"));
        seed("FIN1000000002", 3L, AccountType.SAVINGS, new BigDecimal("42000.00"));
    }

    private void seed(String accountNumber, Long userId, AccountType type, BigDecimal balance) {
        if (!repository.existsByAccountNumber(accountNumber)) {
            repository.save(new BankAccount(accountNumber, userId, type, balance));
        }
    }
}