package com.fincore.ledger.controller;

import com.fincore.ledger.dto.DoubleEntryResponse;
import com.fincore.ledger.dto.LedgerEntryResponse;
import com.fincore.ledger.dto.RecordLedgerRequest;
import com.fincore.ledger.service.LedgerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ledger")
@Tag(name = "Ledger", description = "Immutable double-entry bookkeeping endpoints")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping("/entries")
    @Operation(summary = "Record balanced debit and credit ledger entries")
    public ResponseEntity<DoubleEntryResponse> recordDoubleEntry(@Valid @RequestBody RecordLedgerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ledgerService.recordDoubleEntry(request));
    }

    @GetMapping("/reference/{transactionReference}")
    @Operation(summary = "Get double-entry ledger records by transaction reference")
    public ResponseEntity<DoubleEntryResponse> getByReference(@PathVariable String transactionReference) {
        return ResponseEntity.ok(ledgerService.getByTransactionReference(transactionReference));
    }

    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "Get ledger history for an account number")
    public ResponseEntity<List<LedgerEntryResponse>> getByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(ledgerService.getByAccountNumber(accountNumber));
    }

    @GetMapping
    @Operation(summary = "List all ledger entries")
    public ResponseEntity<List<LedgerEntryResponse>> getAllEntries() {
        return ResponseEntity.ok(ledgerService.getAllEntries());
    }
}