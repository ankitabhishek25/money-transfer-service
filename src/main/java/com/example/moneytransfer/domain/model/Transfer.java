package com.example.moneytransfer.domain.model;

import com.example.moneytransfer.domain.exception.InvalidTransferException;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.ExchangeRate;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.TransferId;

import java.time.Instant;
import java.util.Objects;

public class Transfer {

    private final TransferId id;
    private final AccountId sourceAccountId;
    private final AccountId destinationAccountId;
    private final Money sourceAmount;
    private final Money destinationAmount;
    private final ExchangeRate exchangeRate;
    private final TransferStatus status;
    private final Instant createdAt;
    private final String idempotencyKey;

    private Transfer(
            TransferId id,
            AccountId sourceAccountId,
            AccountId destinationAccountId,
            Money sourceAmount,
            Money destinationAmount,
            ExchangeRate exchangeRate,
            TransferStatus status,
            Instant createdAt,
            String idempotencyKey) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.sourceAccountId = Objects.requireNonNull(sourceAccountId, "source account is required");
        this.destinationAccountId = Objects.requireNonNull(destinationAccountId, "destination account is required");
        this.sourceAmount = Objects.requireNonNull(sourceAmount, "source amount is required");
        this.destinationAmount = Objects.requireNonNull(destinationAmount, "destination amount is required");
        this.exchangeRate = exchangeRate;
        this.status = Objects.requireNonNull(status, "status is required");
        this.createdAt = Objects.requireNonNull(createdAt, "created timestamp is required");
        this.idempotencyKey = idempotencyKey;
    }

    public static Transfer completed(
            TransferId id,
            AccountId sourceAccountId,
            AccountId destinationAccountId,
            Money sourceAmount,
            Money destinationAmount,
            ExchangeRate exchangeRate,
            Instant createdAt) {
        if (sourceAccountId.equals(destinationAccountId)) {
            throw new InvalidTransferException("Source and destination accounts must be different");
        }
        if (!sourceAmount.isPositive()) {
            throw new InvalidTransferException("Transfer amount must be positive");
        }
        return new Transfer(
                id,
                sourceAccountId,
                destinationAccountId,
                sourceAmount,
                destinationAmount,
                exchangeRate,
                TransferStatus.COMPLETED,
                createdAt,
                null);
    }

    public static Transfer completed(
            TransferId id,
            AccountId sourceAccountId,
            AccountId destinationAccountId,
            Money sourceAmount,
            Money destinationAmount,
            ExchangeRate exchangeRate,
            Instant createdAt,
            String idempotencyKey) {
        if (sourceAccountId.equals(destinationAccountId)) {
            throw new InvalidTransferException("Source and destination accounts must be different");
        }
        if (!sourceAmount.isPositive()) {
            throw new InvalidTransferException("Transfer amount must be positive");
        }
        return new Transfer(
                id,
                sourceAccountId,
                destinationAccountId,
                sourceAmount,
                destinationAmount,
                exchangeRate,
                TransferStatus.COMPLETED,
                createdAt,
                idempotencyKey);
    }

    public TransferId id() {
        return id;
    }

    public AccountId sourceAccountId() {
        return sourceAccountId;
    }

    public AccountId destinationAccountId() {
        return destinationAccountId;
    }

    public Money sourceAmount() {
        return sourceAmount;
    }

    public Money destinationAmount() {
        return destinationAmount;
    }

    public ExchangeRate exchangeRate() {
        return exchangeRate;
    }

    public TransferStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public String idempotencyKey() {
        return idempotencyKey;
    }
}
