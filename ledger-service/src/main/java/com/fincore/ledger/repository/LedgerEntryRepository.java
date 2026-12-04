package com.fincore.ledger.repository;

import com.fincore.ledger.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByTransactionReference(String transactionReference);
    List<LedgerEntry> findByAccountNumberOrderByCreatedAtDesc(String accountNumber);
    boolean existsByTransactionReference(String transactionReference);
}