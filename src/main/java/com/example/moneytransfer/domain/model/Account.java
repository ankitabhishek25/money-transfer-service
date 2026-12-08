package com.example.moneytransfer.domain.model;

import com.example.moneytransfer.domain.exception.InsufficientFundsException;
import com.example.moneytransfer.domain.exception.InvalidAccountException;
import com.example.moneytransfer.domain.exception.InvalidMoneyException;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.UserId;

import java.time.ZoneId;
import java.util.Objects;

public class Account {

    private final AccountId id;
    private final UserId ownerId;
    private final CurrencyCode currency;
    private final ZoneId businessTimezone;
    private Money balance;

    public Account(AccountId id, UserId ownerId, Money initialBalance, ZoneId businessTimezone) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.ownerId = Objects.requireNonNull(ownerId, "owner ID is required");
        this.balance = Objects.requireNonNull(initialBalance, "initial balance is required");
        this.currency = initialBalance.currency();
        this.businessTimezone = Objects.requireNonNull(businessTimezone, "business timezone is required");
    }

    public void debit(Money amount) {
        assertPositiveAndSameCurrency(amount);
        if (!balance.isGreaterThanOrEqualTo(amount)) {
            throw new InsufficientFundsException("Source account has insufficient funds");
        }
        balance = balance.minus(amount);
    }

    public void credit(Money amount) {
        assertPositiveAndSameCurrency(amount);
        balance = balance.plus(amount);
    }

    private void assertPositiveAndSameCurrency(Money amount) {
        if (!amount.isPositive()) {
            throw new InvalidMoneyException("Transfer amount must be positive");
        }
        if (!amount.currency().equals(currency)) {
            throw new InvalidAccountException("Account currency does not match the operation currency");
        }
    }

    public AccountId id() {
        return id;
    }

    public UserId ownerId() {
        return ownerId;
    }

    public CurrencyCode currency() {
        return currency;
    }

    public Money balance() {
        return balance;
    }

    public ZoneId businessTimezone() {
        return businessTimezone;
    }
}
