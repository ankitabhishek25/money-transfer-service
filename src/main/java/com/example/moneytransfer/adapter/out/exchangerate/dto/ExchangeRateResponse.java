package com.example.moneytransfer.adapter.out.exchangerate.dto;

import java.math.BigDecimal;

public record ExchangeRateResponse(
        String sourceCurrency,
        String destinationCurrency,
        BigDecimal rate) {
}
