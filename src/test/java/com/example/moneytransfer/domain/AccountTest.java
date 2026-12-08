package com.example.moneytransfer.domain;

import com.example.moneytransfer.domain.exception.InsufficientFundsException;
import com.example.moneytransfer.domain.exception.InvalidAccountException;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTest {

    @Test
    void debitsAndCreditsBalance() {
        Account account = new Account(
                AccountId.of("ACC-1"),
                UserId.random(),
                Money.of("100", "EUR"),
                ZoneId.of("UTC"));

        account.debit(Money.of("40", "EUR"));
        account.credit(Money.of("15", "EUR"));

        assertEquals(Money.of("75", "EUR"), account.balance());
    }

    @Test
    void rejectsDebitWhenBalanceIsInsufficient() {
        Account account = new Account(
                AccountId.of("ACC-1"),
                UserId.random(),
                Money.of("20", "EUR"),
                ZoneId.of("UTC"));

        assertThrows(InsufficientFundsException.class,
                () -> account.debit(Money.of("21", "EUR")));
        assertEquals(Money.of("20", "EUR"), account.balance());
    }

    @Test
    void rejectsOperationsInAnotherCurrency() {
        Account account = new Account(
                AccountId.of("ACC-1"),
                UserId.random(),
                Money.of("20", "EUR"),
                ZoneId.of("UTC"));

        assertThrows(InvalidAccountException.class,
                () -> account.credit(Money.of("10", "USD")));
    }
}
