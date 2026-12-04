package com.fincore.ledger.exception;

public class ImmutableLedgerException extends RuntimeException {
    public ImmutableLedgerException(String message) {
        super(message);
    }
}