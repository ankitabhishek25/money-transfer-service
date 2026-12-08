package com.example.moneytransfer.application.dto;

import java.math.BigDecimal;
import java.util.Objects;

public record TransferCommand(
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        String idempotencyKey) {

    public TransferCommand {
        Objects.requireNonNull(sourceAccountId, "source account ID is required");
        Objects.requireNonNull(destinationAccountId, "destination account ID is required");
        Objects.requireNonNull(amount, "amount is required");
    }
}
