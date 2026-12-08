package com.example.moneytransfer.domain.valueobject;

import com.example.moneytransfer.domain.exception.InvalidMoneyException;

import java.util.Currency;

public record CurrencyCode(String value) {

    public CurrencyCode {
        if (value == null || value.isBlank()) {
            throw new InvalidMoneyException("Currency code is required");
        }
        value = value.trim().toUpperCase();
        try {
            Currency.getInstance(value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidMoneyException("Unsupported currency code: " + value);
        }
    }

    public static CurrencyCode of(String value) {
        return new CurrencyCode(value);
    }

    public int defaultFractionDigits() {
        return Currency.getInstance(value).getDefaultFractionDigits();
    }
}
