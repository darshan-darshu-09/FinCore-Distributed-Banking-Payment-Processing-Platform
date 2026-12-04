package com.fincore.ledger.service;

import com.fincore.ledger.dto.DoubleEntryResponse;
import com.fincore.ledger.dto.LedgerEntryResponse;
import com.fincore.ledger.dto.RecordLedgerRequest;
import com.fincore.ledger.entity.EntryType;
import com.fincore.ledger.entity.LedgerEntry;
import com.fincore.ledger.exception.LedgerValidationException;
import com.fincore.ledger.repository.LedgerEntryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class LedgerService {

    private final LedgerEntryRepository repository;

    public LedgerService(LedgerEntryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public DoubleEntryResponse recordDoubleEntry(RecordLedgerRequest request) {
        if (request.debitAccountNumber().equals(request.creditAccountNumber())) {
            throw new LedgerValidationException("Debit and credit accounts cannot be identical");
        }

        if (repository.existsByTransactionReference(request.transactionReference())) {
            return getByTransactionReference(request.transactionReference());
        }

        BigDecimal amount = request.amount().setScale(2, RoundingMode.HALF_UP);
        String currency = (request.currency() != null && !request.currency().isBlank()) ? request.currency() : "INR";
        String description = request.description() != null ? request.description() : "Fund transfer";

        LedgerEntry debitEntry = new LedgerEntry(
                request.transactionReference(),
                request.debitAccountNumber(),
                EntryType.DEBIT,
                amount,
                currency,
                description
        );

        LedgerEntry creditEntry = new LedgerEntry(
                request.transactionReference(),
                request.creditAccountNumber(),
                EntryType.CREDIT,
                amount,
                currency,
                description
        );

        if (debitEntry.getAmount().compareTo(creditEntry.getAmount()) != 0) {
            throw new LedgerValidationException("Double-entry imbalance: debit and credit amounts must match");
        }

        List<LedgerEntry> saved = repository.saveAll(List.of(debitEntry, creditEntry));
        return buildDoubleEntryResponse(request.transactionReference(), saved);
    }

    public DoubleEntryResponse getByTransactionReference(String transactionReference) {
        List<LedgerEntry> entries = repository.findByTransactionReference(transactionReference);
        return buildDoubleEntryResponse(transactionReference, entries);
    }

    public List<LedgerEntryResponse> getByAccountNumber(String accountNumber) {
        return repository.findByAccountNumberOrderByCreatedAtDesc(accountNumber).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<LedgerEntryResponse> getAllEntries() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(this::toResponse)
                .toList();
    }

    private DoubleEntryResponse buildDoubleEntryResponse(String ref, List<LedgerEntry> entries) {
        BigDecimal totalDebit = entries.stream()
                .filter(e -> e.getEntryType() == EntryType.DEBIT)
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredit = entries.stream()
                .filter(e -> e.getEntryType() == EntryType.CREDIT)
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean balanced = !entries.isEmpty() && totalDebit.compareTo(totalCredit) == 0;
        return new DoubleEntryResponse(
                ref,
                totalDebit,
                totalCredit,
                balanced,
                entries.stream().map(this::toResponse).toList()
        );
    }

    private LedgerEntryResponse toResponse(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(),
                entry.getTransactionReference(),
                entry.getAccountNumber(),
                entry.getEntryType().name(),
                entry.getAmount(),
                entry.getCurrency(),
                entry.getDescription(),
                entry.getCreatedAt()
        );
    }
}