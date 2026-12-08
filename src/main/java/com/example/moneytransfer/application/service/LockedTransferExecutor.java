package com.example.moneytransfer.application.service;

import com.example.moneytransfer.application.dto.TransferResult;
import com.example.moneytransfer.application.exception.ResourceNotFoundException;
import com.example.moneytransfer.application.port.out.AccountRepositoryPort;
import com.example.moneytransfer.application.port.out.ClockPort;
import com.example.moneytransfer.application.port.out.IdGeneratorPort;
import com.example.moneytransfer.application.port.out.TransferRepositoryPort;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.policy.TransferPolicy;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.ExchangeRate;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.TransferId;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Component
public class LockedTransferExecutor {

    private final AccountRepositoryPort accounts;
    private final TransferRepositoryPort transfers;
    private final ClockPort clock;
    private final IdGeneratorPort ids;
    private final TransferPolicy transferPolicy;

    public LockedTransferExecutor(
            AccountRepositoryPort accounts,
            TransferRepositoryPort transfers,
            ClockPort clock,
            IdGeneratorPort ids,
            TransferPolicy transferPolicy) {
        this.accounts = accounts;
        this.transfers = transfers;
        this.clock = clock;
        this.ids = ids;
        this.transferPolicy = transferPolicy;
    }

    @Transactional
    public TransferResult execute(
            AccountId sourceId,
            AccountId destinationId,
            Money sourceAmount,
            ExchangeRate exchangeRate,
            String idempotencyKey) {
        List<AccountId> orderedIds = List.of(sourceId, destinationId).stream()
                .sorted(Comparator.comparing(AccountId::value))
                .toList();
        List<Account> lockedAccounts = accounts.findByIdForUpdate(orderedIds);
        if (lockedAccounts.size() != 2) {
            throw new ResourceNotFoundException("Account", "one or more accounts");
        }

        Account source = lockedAccounts.stream()
                .filter(account -> account.id().equals(sourceId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Account", sourceId.value()));
        Account destination = lockedAccounts.stream()
                .filter(account -> account.id().equals(destinationId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Account", destinationId.value()));

        Instant occurredAt = clock.now();
        LocalDate businessDate = occurredAt.atZone(source.businessTimezone()).toLocalDate();
        Instant start = businessDate.atStartOfDay(source.businessTimezone()).toInstant();
        Instant end = businessDate.plusDays(1).atStartOfDay(source.businessTimezone()).toInstant();
        List<Transfer> successfulTransfers =
                transfers.findSuccessfulBySourceAccountAndPeriod(sourceId, start, end);

        transferPolicy.validate(source, destination, sourceAmount, occurredAt, successfulTransfers);

        Money destinationAmount = exchangeRate == null
                ? sourceAmount
                : exchangeRate.convert(sourceAmount);

        source.debit(sourceAmount);
        destination.credit(destinationAmount);
        accounts.save(source);
        accounts.save(destination);

        Transfer transfer = Transfer.completed(
                TransferId.of(ids.transferId()),
                sourceId,
                destinationId,
                sourceAmount,
                destinationAmount,
                exchangeRate,
                occurredAt,
                idempotencyKey);
        return toResult(transfers.save(transfer));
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
