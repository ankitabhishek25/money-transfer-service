package com.example.moneytransfer.domain.valueobject;

import com.example.moneytransfer.domain.exception.InvalidAccountException;

import java.util.UUID;

public record UserId(UUID value) {

    public UserId {
        if (value == null) {
            throw new InvalidAccountException("User ID is required");
        }
    }

    public static UserId random() {
        return new UserId(UUID.randomUUID());
    }
}
