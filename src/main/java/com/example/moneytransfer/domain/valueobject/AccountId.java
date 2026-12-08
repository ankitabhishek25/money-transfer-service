package com.example.moneytransfer.domain.valueobject;

import com.example.moneytransfer.domain.exception.InvalidAccountException;

public record AccountId(String value) {

    public AccountId {
        if (value == null || value.isBlank()) {
            throw new InvalidAccountException("Account ID is required");
        }
    }

    public static AccountId of(String value) {
        return new AccountId(value);
    }
}
