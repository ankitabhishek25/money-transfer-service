package com.example.moneytransfer.domain;

import com.example.moneytransfer.domain.exception.InsufficientFundsException;
import com.example.moneytransfer.domain.exception.InvalidTransferException;
import com.example.moneytransfer.domain.exception.TransferLimitExceededException;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.policy.TransferPolicy;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.TransferId;
import com.example.moneytransfer.domain.valueobject.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferPolicyTest {

    private TransferPolicy policy;
    private Account source;
    private Account destination;
    private Instant now;

    @BeforeEach
    void setUp() {
        policy = new TransferPolicy();
        source = new Account(
                AccountId.of("ACC-1"),
                UserId.random(),
                Money.of("5000", "EUR"),
                ZoneId.of("Europe/Paris"));
        destination = new Account(
                AccountId.of("ACC-2"),
                UserId.random(),
                Money.of("1000", "EUR"),
                ZoneId.of("Europe/Paris"));
        now = Instant.parse("2026-12-08T10:00:00Z");
    }

    @Test
    void rejectsSameAccount() {
        assertThrows(InvalidTransferException.class,
                () -> policy.validate(source, source, Money.of("100", "EUR"), now, List.of()));
    }

    @Test
    void rejectsInvalidAmount() {
        assertThrows(InvalidTransferException.class,
                () -> policy.validate(source, destination, Money.of("0", "EUR"), now, List.of()));
    }

    @Test
    void rejectsSingleTransferAboveLimit() {
        assertThrows(TransferLimitExceededException.class,
                () -> policy.validate(source, destination, Money.of("1000.01", "EUR"), now, List.of()));
    }

    @Test
    void rejectsInsufficientFunds() {
        Account lowBalanceSource = new Account(
                AccountId.of("ACC-LOW"),
                UserId.random(),
                Money.of("50", "EUR"),
                ZoneId.of("Europe/Paris"));

        assertThrows(InsufficientFundsException.class,
                () -> policy.validate(lowBalanceSource, destination, Money.of("100", "EUR"), now, List.of()));
    }

    @Test
    void rejectsCrossCurrencyAmountAboveLimit() {
        Account usdDestination = new Account(
                AccountId.of("ACC-USD"),
                UserId.random(),
                Money.of("100", "USD"),
                ZoneId.of("UTC"));

        assertThrows(TransferLimitExceededException.class,
                () -> policy.validate(source, usdDestination, Money.of("500.01", "EUR"), now, List.of()));
    }

    @Test
    void allowsCrossCurrencyAmountAtLimit() {
        Account usdDestination = new Account(
                AccountId.of("ACC-USD"),
                UserId.random(),
                Money.of("100", "USD"),
                ZoneId.of("UTC"));

        assertDoesNotThrow(
                () -> policy.validate(source, usdDestination, Money.of("500", "EUR"), now, List.of()));
    }

    @Test
    void rejectsDailyLimitWhenSuccessfulTransfersCrossLimit() {
        Transfer transfer = Transfer.completed(
                TransferId.of("TR-1"),
                source.id(),
                destination.id(),
                Money.of("2000", "EUR"),
                Money.of("2000", "EUR"),
                null,
                now);

        assertThrows(TransferLimitExceededException.class,
                () -> policy.validate(source, destination, Money.of("600", "EUR"), now, List.of(transfer)));
    }

    @Test
    void ignoresPreviousTransfersOutsideBusinessDay() {
        Transfer transfer = Transfer.completed(
                TransferId.of("TR-OLD"),
                source.id(),
                destination.id(),
                Money.of("2000", "EUR"),
                Money.of("2000", "EUR"),
                null,
                Instant.parse("2026-12-07T10:00:00Z"));

        assertDoesNotThrow(
                () -> policy.validate(source, destination, Money.of("600", "EUR"), now, List.of(transfer)));
    }

    @Test
    void allowsTransferBelowAllLimits() {
        assertDoesNotThrow(
                () -> policy.validate(source, destination, Money.of("200", "EUR"), now, List.of()));
    }
}
