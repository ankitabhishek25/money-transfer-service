package com.example.moneytransfer.domain;

import com.example.moneytransfer.domain.exception.InvalidMoneyException;
import com.example.moneytransfer.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoneyTest {

    @Test
    void acceptsWholeAndSupportedFractionalAmounts() {
        assertEquals(Money.of("100.00", "EUR"), Money.of("100", "EUR"));
        assertEquals(Money.of("100.50", "EUR"), Money.of("100.5", "EUR"));
        assertEquals(Money.of("100.99", "USD"), Money.of("100.99", "USD"));
    }

    @Test
    void rejectsAmountsWithExcessiveCurrencyPrecision() {
        assertThrows(InvalidMoneyException.class, () -> Money.of("100.999", "EUR"));
        assertThrows(InvalidMoneyException.class, () -> Money.of("100.999", "USD"));
    }

    @Test
    void preservesMoneyArithmetic() {
        Money total = Money.of("100.50", "EUR").plus(Money.of("0.25", "EUR"));

        assertEquals(Money.of("100.75", "EUR"), total);
        assertEquals(Money.of("100.50", "EUR"), total.minus(Money.of("0.25", "EUR")));
        assertTrue(total.isGreaterThan(Money.of("100.50", "EUR")));
        assertTrue(total.isGreaterThanOrEqualTo(Money.of("100.75", "EUR")));
    }
}
