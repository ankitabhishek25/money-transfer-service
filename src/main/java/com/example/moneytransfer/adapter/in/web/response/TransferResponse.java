package com.example.moneytransfer.adapter.in.web.response;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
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
