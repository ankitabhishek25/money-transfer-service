package com.example.moneytransfer.application.service;

import com.example.moneytransfer.application.dto.TransferCommand;
import com.example.moneytransfer.application.dto.TransferResult;
import com.example.moneytransfer.application.exception.DuplicateResourceException;
import com.example.moneytransfer.application.exception.ResourceNotFoundException;
import com.example.moneytransfer.application.port.in.TransferUseCase;
import com.example.moneytransfer.application.port.out.AccountRepositoryPort;
import com.example.moneytransfer.application.port.out.ClockPort;
import com.example.moneytransfer.application.port.out.ExchangeRatePort;
import com.example.moneytransfer.application.port.out.IdGeneratorPort;
import com.example.moneytransfer.application.port.out.TransferRepositoryPort;
import com.example.moneytransfer.domain.exception.InvalidTransferException;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import com.example.moneytransfer.domain.valueobject.ExchangeRate;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.TransferId;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service
public class TransferApplicationService implements TransferUseCase {

    private final AccountRepositoryPort accounts;
    private final TransferRepositoryPort transfers;
    private final ExchangeRatePort exchangeRates;
    private final LockedTransferExecutor lockedTransferExecutor;

    public TransferApplicationService(
            AccountRepositoryPort accounts,
            TransferRepositoryPort transfers,
            ExchangeRatePort exchangeRates,
            LockedTransferExecutor lockedTransferExecutor) {
        this.accounts = accounts;
        this.transfers = transfers;
        this.exchangeRates = exchangeRates;
        this.lockedTransferExecutor = lockedTransferExecutor;
    }

    @Override
    public TransferResult transfer(TransferCommand command) {
        if (command.idempotencyKey() != null
                && !command.idempotencyKey().isBlank()) {
            var existing = transfers.findByIdempotencyKey(command.idempotencyKey());
            if (existing.isPresent()) {
                Transfer transfer = existing.get();
                if (!isSameRequest(transfer, command)) {
                    throw new DuplicateResourceException(
                            "Idempotency key has already been used with different transfer details");
                }
                return toResult(transfer);
            }
        }

        AccountId sourceId = AccountId.of(command.sourceAccountId());
        AccountId destinationId = AccountId.of(command.destinationAccountId());
        if (sourceId.equals(destinationId)) {
            throw new InvalidTransferException("Source and destination accounts must be different");
        }

        Account source = accounts.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", sourceId.value()));
        Account destination = accounts.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", destinationId.value()));

        CurrencyCode sourceCurrency = source.currency();
        Money sourceAmount = new Money(command.amount(), sourceCurrency);
        ExchangeRate exchangeRate = sourceCurrency.equals(destination.currency())
                ? null
                : exchangeRates.getRate(sourceCurrency, destination.currency());

        return lockedTransferExecutor.execute(
                sourceId,
                destinationId,
                sourceAmount,
                exchangeRate,
                command.idempotencyKey());
    }

    private boolean isSameRequest(Transfer transfer, TransferCommand command) {
        if (!transfer.sourceAccountId().value().equals(command.sourceAccountId())
                || !transfer.destinationAccountId().value().equals(command.destinationAccountId())) {
            return false;
        }
        Money requestedAmount = new Money(command.amount(), transfer.sourceAmount().currency());
        return transfer.sourceAmount().amount().compareTo(requestedAmount.amount()) == 0;
    }

    @Override
    public TransferResult get(String transferId) {
        Transfer transfer = transfers.findById(TransferId.of(transferId))
                .orElseThrow(() -> new ResourceNotFoundException("Transfer", transferId));
        return toResult(transfer);
    }

    @Override
    public List<TransferResult> listForAccount(String accountId) {
        AccountId id = AccountId.of(accountId);
        if (accounts.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Account", accountId);
        }
        return transfers.findByAccount(id).stream()
                .map(this::toResult)
                .toList();
    }

    private TransferResult toResult(Transfer transfer) {
        return new TransferResult(
                transfer.id().value(),
                transfer.sourceAccountId().value(),
                transfer.destinationAccountId().value(),
                transfer.sourceAmount().amount(),
                transfer.sourceAmount().currency().value(),
                transfer.destinationAmount().amount(),
                transfer.destinationAmount().currency().value(),
                transfer.exchangeRate() == null ? null : transfer.exchangeRate().value(),
                transfer.status().name(),
                transfer.createdAt());
    }
}
