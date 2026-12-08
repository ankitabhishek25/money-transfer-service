package com.example.moneytransfer.application.dto;

import java.math.BigDecimal;

public record AccountResult(
        String id,
        java.util.UUID ownerId,
        String currency,
        BigDecimal balance,
        String timezone) {
}
