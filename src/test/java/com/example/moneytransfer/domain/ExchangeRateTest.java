package com.example.moneytransfer.domain;

import com.example.moneytransfer.domain.exception.InvalidMoneyException;
import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import com.example.moneytransfer.domain.valueobject.ExchangeRate;
import com.example.moneytransfer.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExchangeRateTest {

    @Test
    void convertsAndRoundsDestinationAmount() {
        ExchangeRate rate = new ExchangeRate(
                new BigDecimal("1.125"),
                CurrencyCode.of("EUR"),
                CurrencyCode.of("USD"));

        Money destination = rate.convert(Money.of("10", "EUR"));

        assertEquals(Money.of("11.25", "USD"), destination);
    }

    @Test
    void rejectsNonPositiveRate() {
        assertThrows(InvalidMoneyException.class,
                () -> new ExchangeRate(
                        BigDecimal.ZERO,
                        CurrencyCode.of("EUR"),
                        CurrencyCode.of("USD")));
    }

    @Test
    void rejectsSourceAmountWithDifferentCurrency() {
        ExchangeRate rate = new ExchangeRate(
                new BigDecimal("1.10"),
                CurrencyCode.of("EUR"),
                CurrencyCode.of("USD"));

        assertThrows(InvalidMoneyException.class,
                () -> rate.convert(Money.of("10", "GBP")));
    }
}
