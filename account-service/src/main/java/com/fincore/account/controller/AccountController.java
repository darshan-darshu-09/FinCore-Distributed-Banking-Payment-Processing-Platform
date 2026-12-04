package com.fincore.account.controller;

import com.fincore.account.dto.*;
import com.fincore.account.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Accounts", description = "Bank account creation, balance lookup, and transfer execution")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @Operation(summary = "Create a new bank account for the authenticated customer")
    public ResponseEntity<AccountResponse> createAccount(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody(required = false) CreateAccountRequest request) {
        CreateAccountRequest effectiveRequest = request != null ? request : new CreateAccountRequest(null, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(userId, effectiveRequest));
    }

    @GetMapping("/me")
    @Operation(summary = "List bank accounts owned by the authenticated customer")
    public ResponseEntity<List<AccountResponse>> getMyAccounts(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(accountService.getAccountsByUserId(userId));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "List bank accounts by userId")
    public ResponseEntity<List<AccountResponse>> getAccountsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getAccountsByUserId(userId));
    }

    @GetMapping("/{accountNumber}")
    @Operation(summary = "Get account details by account number (Redis cached)")
    public ResponseEntity<AccountResponse> getAccountByNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccountByNumber(accountNumber));
    }

    @GetMapping("/{accountNumber}/balance")
    @Operation(summary = "Get account balance by account number (Redis cached)")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getBalance(accountNumber));
    }

    @PatchMapping("/{accountNumber}/status")
    @Operation(summary = "Activate or deactivate a bank account")
    public ResponseEntity<AccountResponse> updateStatus(
            @PathVariable String accountNumber,
            @Valid @RequestBody AccountStatusRequest request) {
        return ResponseEntity.ok(accountService.updateStatus(accountNumber, request.status()));
    }

    @PostMapping("/internal/transfer")
    @Operation(summary = "Atomically debit sender and credit receiver (internal service endpoint)")
    public ResponseEntity<InternalTransferResponse> executeTransfer(
            @Valid @RequestBody InternalTransferRequest request) {
        return ResponseEntity.ok(accountService.executeTransfer(request));
    }

    @GetMapping
    @Operation(summary = "List all bank accounts (Admin)")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }
}