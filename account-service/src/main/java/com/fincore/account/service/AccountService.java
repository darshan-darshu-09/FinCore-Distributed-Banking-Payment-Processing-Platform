package com.fincore.account.service;

import com.fincore.account.config.RedisConfig;
import com.fincore.account.dto.*;
import com.fincore.account.entity.AccountStatus;
import com.fincore.account.entity.AccountType;
import com.fincore.account.entity.BankAccount;
import com.fincore.account.exception.AccountException;
import com.fincore.account.repository.BankAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final BankAccountRepository repository;
    private final CacheManager cacheManager;
    private final RestTemplate restTemplate;

    public AccountService(BankAccountRepository repository,
                          CacheManager cacheManager,
                          RestTemplate restTemplate) {
        this.repository = repository;
        this.cacheManager = cacheManager;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public AccountResponse createAccount(Long userId, CreateAccountRequest request) {
        String accountNumber = generateUniqueAccountNumber();
        AccountType type = request.accountType() != null ? request.accountType() : AccountType.SAVINGS;
        BigDecimal openingBalance = request.initialDeposit() != null
                ? request.initialDeposit().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BankAccount account = new BankAccount(accountNumber, userId, type, openingBalance);
        BankAccount saved = repository.save(account);

        linkAccountToUserProfile(userId, saved.getAccountNumber());
        return toResponse(saved);
    }

    public List<AccountResponse> getAccountsByUserId(Long userId) {
        return repository.findByUserId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Cacheable(value = RedisConfig.ACCOUNT_DETAILS_CACHE, key = "#accountNumber")
    public AccountResponse getAccountByNumber(String accountNumber) {
        BankAccount account = repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountException("Account not found: " + accountNumber, HttpStatus.NOT_FOUND));
        return toResponse(account);
    }

    @Cacheable(value = RedisConfig.ACCOUNT_BALANCES_CACHE, key = "#accountNumber")
    public BalanceResponse getBalance(String accountNumber) {
        BankAccount account = repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountException("Account not found: " + accountNumber, HttpStatus.NOT_FOUND));
        return new BalanceResponse(
                account.getAccountNumber(),
                account.getBalance(),
                account.getCurrency(),
                account.getStatus().name()
        );
    }

    @Transactional
    public AccountResponse updateStatus(String accountNumber, AccountStatus status) {
        BankAccount account = repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountException("Account not found: " + accountNumber, HttpStatus.NOT_FOUND));
        account.setStatus(status);
        BankAccount saved = repository.save(account);
        evictAccountCaches(accountNumber);
        return toResponse(saved);
    }

    @Transactional
    public InternalTransferResponse executeTransfer(InternalTransferRequest request) {
        String fromAccNo = request.fromAccountNumber().trim();
        String toAccNo = request.toAccountNumber().trim();

        if (fromAccNo.equals(toAccNo)) {
            throw new AccountException("Sender and receiver accounts must be different", HttpStatus.BAD_REQUEST);
        }

        BigDecimal amount = request.amount().setScale(2, RoundingMode.HALF_UP);

        // Acquire pessimistic write locks in deterministic lexicographical order to prevent deadlocks
        BankAccount firstLocked;
        BankAccount secondLocked;
        if (fromAccNo.compareTo(toAccNo) < 0) {
            firstLocked = lockAccount(fromAccNo);
            secondLocked = lockAccount(toAccNo);
        } else {
            secondLocked = lockAccount(toAccNo);
            firstLocked = lockAccount(fromAccNo);
        }

        BankAccount sender = fromAccNo.equals(firstLocked.getAccountNumber()) ? firstLocked : secondLocked;
        BankAccount receiver = toAccNo.equals(firstLocked.getAccountNumber()) ? firstLocked : secondLocked;

        if (sender.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountException("Sender account is not active: " + fromAccNo, HttpStatus.BAD_REQUEST);
        }
        if (receiver.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountException("Receiver account is not active: " + toAccNo, HttpStatus.BAD_REQUEST);
        }
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new AccountException("Insufficient balance in account: " + fromAccNo, HttpStatus.BAD_REQUEST);
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        repository.save(sender);
        repository.save(receiver);

        evictAccountCaches(fromAccNo);
        evictAccountCaches(toAccNo);

        return new InternalTransferResponse(
                sender.getAccountNumber(),
                receiver.getAccountNumber(),
                sender.getBalance(),
                receiver.getBalance(),
                sender.getCurrency()
        );
    }

    public List<AccountResponse> getAllAccounts() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private BankAccount lockAccount(String accountNumber) {
        return repository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountException("Account not found: " + accountNumber, HttpStatus.NOT_FOUND));
    }

    private void evictAccountCaches(String accountNumber) {
        Cache detailsCache = cacheManager.getCache(RedisConfig.ACCOUNT_DETAILS_CACHE);
        if (detailsCache != null) {
            detailsCache.evict(accountNumber);
        }
        Cache balancesCache = cacheManager.getCache(RedisConfig.ACCOUNT_BALANCES_CACHE);
        if (balancesCache != null) {
            balancesCache.evict(accountNumber);
        }
    }

    private String generateUniqueAccountNumber() {
        String candidate;
        do {
            long number = 1000000000L + (Math.abs(RANDOM.nextLong()) % 9000000000L);
            candidate = "FIN" + number;
        } while (repository.existsByAccountNumber(candidate));
        return candidate;
    }

    private void linkAccountToUserProfile(Long userId, String accountNumber) {
        try {
            restTemplate.postForEntity(
                    "http://user-service/api/users/" + userId + "/accounts",
                    Map.of("accountNumber", accountNumber),
                    Object.class
            );
        } catch (Exception ex) {
            log.warn("Failed to associate account {} with user {}: {}", accountNumber, userId, ex.getMessage());
        }
    }

    private AccountResponse toResponse(BankAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getUserId(),
                account.getAccountType().name(),
                account.getBalance(),
                account.getCurrency(),
                account.getStatus().name(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}