package com.example.moneytransfer.adapter.in.web.response;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        String id,
        UUID ownerId,
        String currency,
        BigDecimal balance,
        String timezone) {
}
