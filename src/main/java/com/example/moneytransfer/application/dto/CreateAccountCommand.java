package com.example.moneytransfer.application.dto;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record CreateAccountCommand(UUID userId, String currency, BigDecimal initialBalance, String timezone) {

    public CreateAccountCommand {
        Objects.requireNonNull(userId, "user ID is required");
        Objects.requireNonNull(currency, "currency is required");
        Objects.requireNonNull(initialBalance, "initial balance is required");
    }
}
