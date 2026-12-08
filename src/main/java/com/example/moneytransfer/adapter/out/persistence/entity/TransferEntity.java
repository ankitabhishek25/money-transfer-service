package com.example.moneytransfer.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transfers")
public class TransferEntity {

    @Id
    @Column(nullable = false, length = 40)
    private String id;

    @Column(name = "source_account_id", nullable = false, length = 40)
    private String sourceAccountId;

    @Column(name = "destination_account_id", nullable = false, length = 40)
    private String destinationAccountId;

    @Column(name = "source_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal sourceAmount;

    @Column(name = "source_currency", nullable = false, length = 3)
    private String sourceCurrency;

    @Column(name = "destination_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal destinationAmount;

    @Column(name = "destination_currency", nullable = false, length = 3)
    private String destinationCurrency;

    @Column(name = "exchange_rate", precision = 19, scale = 8)
    private BigDecimal exchangeRate;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "idempotency_key", unique = true, length = 100)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TransferEntity() {
    }

    public TransferEntity(
            String id,
            String sourceAccountId,
            String destinationAccountId,
            BigDecimal sourceAmount,
            String sourceCurrency,
            BigDecimal destinationAmount,
            String destinationCurrency,
            BigDecimal exchangeRate,
            String status,
            String idempotencyKey,
            Instant createdAt) {
        this.id = id;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.sourceAmount = sourceAmount;
        this.sourceCurrency = sourceCurrency;
        this.destinationAmount = destinationAmount;
        this.destinationCurrency = destinationCurrency;
        this.exchangeRate = exchangeRate;
        this.status = status;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getSourceAccountId() {
        return sourceAccountId;
    }

    public String getDestinationAccountId() {
        return destinationAccountId;
    }

    public BigDecimal getSourceAmount() {
        return sourceAmount;
    }

    public String getSourceCurrency() {
        return sourceCurrency;
    }

    public BigDecimal getDestinationAmount() {
        return destinationAmount;
    }

    public String getDestinationCurrency() {
        return destinationCurrency;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public String getStatus() {
        return status;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
