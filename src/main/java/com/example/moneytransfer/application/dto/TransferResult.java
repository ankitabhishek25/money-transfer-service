package com.example.moneytransfer.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResult(
        String id,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal sourceAmount,
        String sourceCurrency,
        BigDecimal destinationAmount,
        String destinationCurrency,
        BigDecimal exchangeRate,
        String status,
        Instant createdAt) {
}
