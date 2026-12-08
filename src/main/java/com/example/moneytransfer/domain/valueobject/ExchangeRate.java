package com.example.moneytransfer.domain.valueobject;

import com.example.moneytransfer.domain.exception.InvalidMoneyException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record ExchangeRate(BigDecimal value, CurrencyCode sourceCurrency, CurrencyCode destinationCurrency) {

    public ExchangeRate {
        Objects.requireNonNull(value, "exchange rate is required");
        Objects.requireNonNull(sourceCurrency, "source currency is required");
        Objects.requireNonNull(destinationCurrency, "destination currency is required");
        if (value.signum() <= 0) {
            throw new InvalidMoneyException("Exchange rate must be positive");
        }
    }

    public Money convert(Money sourceAmount) {
        if (!sourceAmount.currency().equals(sourceCurrency)) {
            throw new InvalidMoneyException("Source amount currency does not match exchange rate");
        }
        int scale = destinationCurrency.defaultFractionDigits();
        BigDecimal converted = sourceAmount.amount()
                .multiply(value)
                .setScale(scale, RoundingMode.HALF_UP);
        return new Money(converted, destinationCurrency);
    }
}
