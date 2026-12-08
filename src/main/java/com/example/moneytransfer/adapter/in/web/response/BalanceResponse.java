package com.example.moneytransfer.adapter.in.web.response;

import java.math.BigDecimal;

public record BalanceResponse(String accountId, BigDecimal balance) {
}
