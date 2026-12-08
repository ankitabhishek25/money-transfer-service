package com.example.moneytransfer.domain.policy;

import com.example.moneytransfer.domain.exception.InvalidTransferException;
import com.example.moneytransfer.domain.exception.TransferLimitExceededException;
import com.example.moneytransfer.domain.exception.InsufficientFundsException;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.model.TransferStatus;
import com.example.moneytransfer.domain.valueobject.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class TransferPolicy {

    private static final BigDecimal MAX_SINGLE_TRANSFER = new BigDecimal("1000");
    private static final BigDecimal MAX_DAILY_TRANSFER = new BigDecimal("2500");
    private static final BigDecimal MAX_CROSS_CURRENCY_TRANSFER = new BigDecimal("500");

    public void validate(Account source, Account destination, Money sourceAmount,
                         Instant occurredAt, List<Transfer> successfulTransfers) {
        if (source.id().equals(destination.id())) {
            throw new InvalidTransferException("Source and destination accounts must be different");
        }
        if (!sourceAmount.isPositive()) {
            throw new InvalidTransferException("Transfer amount must be positive");
        }
        if (!sourceAmount.currency().equals(source.currency())) {
            throw new InvalidTransferException("Transfer amount currency must match the source account currency");
        }

        validateSingleTransferLimit(sourceAmount);
        validateCrossCurrencyLimit(sourceAmount, source, destination);
        validateDailyLimit(source, sourceAmount, occurredAt, successfulTransfers);

        if (!source.balance().isGreaterThanOrEqualTo(sourceAmount)) {
            throw new InsufficientFundsException("Source account has insufficient funds");
        }
    }

    private void validateSingleTransferLimit(Money sourceAmount) {
        Money maximum = Money.of(MAX_SINGLE_TRANSFER.toPlainString(), sourceAmount.currency().value());
        if (sourceAmount.isGreaterThan(maximum)) {
            throw new TransferLimitExceededException(
                    "A single transfer must not exceed " + maximum.amount() + " " + maximum.currency().value());
        }
    }

    private void validateCrossCurrencyLimit(Money sourceAmount, Account source, Account destination) {
        if (!source.currency().equals(destination.currency())) {
            Money maximum = Money.of(
                    MAX_CROSS_CURRENCY_TRANSFER.toPlainString(),
                    sourceAmount.currency().value());
            if (sourceAmount.isGreaterThan(maximum)) {
                throw new TransferLimitExceededException(
                        "A cross-currency transfer must not exceed "
                                + maximum.amount() + " " + maximum.currency().value());
            }
        }
    }

    private void validateDailyLimit(Account source, Money sourceAmount,
                                    Instant occurredAt, List<Transfer> successfulTransfers) {
        ZoneId timezone = source.businessTimezone();
        LocalDate businessDate = occurredAt.atZone(timezone).toLocalDate();
        BigDecimal successfulSourceAmount = successfulTransfers.stream()
                .filter(transfer -> transfer.status() == TransferStatus.COMPLETED)
                .filter(transfer -> transfer.sourceAccountId().equals(source.id()))
                .filter(transfer -> transfer.createdAt().atZone(timezone).toLocalDate().equals(businessDate))
                .filter(transfer -> transfer.sourceAmount().currency().equals(source.currency()))
                .map(transfer -> transfer.sourceAmount().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal nextDailyTotal = successfulSourceAmount.add(sourceAmount.amount());
        if (nextDailyTotal.compareTo(MAX_DAILY_TRANSFER) > 0) {
            throw new TransferLimitExceededException(
                    "Daily transfer limit of " + MAX_DAILY_TRANSFER + " "
                            + source.currency().value() + " would be exceeded");
        }
    }
}
