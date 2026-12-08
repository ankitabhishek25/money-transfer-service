package com.example.moneytransfer.domain.valueobject;

import com.example.moneytransfer.domain.exception.InvalidTransferException;

public record TransferId(String value) {

    public TransferId {
        if (value == null || value.isBlank()) {
            throw new InvalidTransferException("Transfer ID is required");
        }
    }

    public static TransferId of(String value) {
        return new TransferId(value);
    }
}
