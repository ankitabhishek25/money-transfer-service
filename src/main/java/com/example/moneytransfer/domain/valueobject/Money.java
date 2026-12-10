package com.example.moneytransfer.domain.valueobject;

import com.example.moneytransfer.domain.exception.InvalidMoneyException;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal amount, CurrencyCode currency) {

    public Money {
        Objects.requireNonNull(currency, "currency is required");
        Objects.requireNonNull(amount, "amount is required");
        if (amount.signum() < 0) {
            throw new InvalidMoneyException("Money amount must not be negative");
        }
        int scale = currency.defaultFractionDigits();
        if (amount.scale() > scale) {
            throw new InvalidMoneyException(
                    "Amount must not have more than " + scale + " decimal places for " + currency.value());
        }
        amount = amount.setScale(scale);
    }

    public static Money of(String amount, String currency) {
        return new Money(new BigDecimal(amount), CurrencyCode.of(currency));
    }

    public static Money zero(CurrencyCode currency) {
        int scale = currency.defaultFractionDigits();
        return new Money(BigDecimal.ZERO.setScale(scale), currency);
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public Money plus(Money other) {
        assertSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money minus(Money other) {
        assertSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public boolean isGreaterThan(Money other) {
        assertSameCurrency(other);
        return amount.compareTo(other.amount) > 0;
    }

    public boolean isGreaterThanOrEqualTo(Money other) {
        assertSameCurrency(other);
        return amount.compareTo(other.amount) >= 0;
    }

    private void assertSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new InvalidMoneyException("Monetary operations require the same currency");
        }
    }
}
