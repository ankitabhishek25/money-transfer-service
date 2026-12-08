package com.example.moneytransfer.adapter.out.persistence.mapper;

import com.example.moneytransfer.adapter.out.persistence.entity.AccountEntity;
import com.example.moneytransfer.adapter.out.persistence.entity.TransferEntity;
import com.example.moneytransfer.adapter.out.persistence.entity.UserEntity;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.model.TransferStatus;
import com.example.moneytransfer.domain.model.User;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import com.example.moneytransfer.domain.valueobject.ExchangeRate;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.TransferId;
import com.example.moneytransfer.domain.valueobject.UserId;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;

@Component
public class PersistenceMapper {

    public UserEntity toUserEntity(User user) {
        Instant now = Instant.now();
        return new UserEntity(
                user.id().value(),
                user.name(),
                user.email(),
                now,
                now);
    }

    public User toUser(UserEntity entity) {
        return new User(new UserId(entity.getId()), entity.getName(), entity.getEmail());
    }

    public AccountEntity toAccountEntity(Account account) {
        Instant now = Instant.now();
        return new AccountEntity(
                account.id().value(),
                account.ownerId().value(),
                account.currency().value(),
                account.balance().amount(),
                account.businessTimezone().getId(),
                now,
                now);
    }

    public Account toAccount(AccountEntity entity) {
        return new Account(
                AccountId.of(entity.getId()),
                new UserId(entity.getUserId()),
                new Money(
                        entity.getBalance(),
                        CurrencyCode.of(entity.getCurrency())),
                ZoneId.of(entity.getBusinessTimezone()));
    }

    public AccountEntity mergeAccount(AccountEntity entity, Account account) {
        entity.setBalance(account.balance().amount());
        entity.setUpdatedAt(Instant.now());
        return entity;
    }

    public TransferEntity toTransferEntity(Transfer transfer) {
        return new TransferEntity(
                transfer.id().value(),
                transfer.sourceAccountId().value(),
                transfer.destinationAccountId().value(),
                transfer.sourceAmount().amount(),
                transfer.sourceAmount().currency().value(),
                transfer.destinationAmount().amount(),
                transfer.destinationAmount().currency().value(),
                transfer.exchangeRate() == null ? null : transfer.exchangeRate().value(),
                transfer.status().name(),
                transfer.idempotencyKey(),
                transfer.createdAt());
    }

    public Transfer toTransfer(TransferEntity entity) {
        ExchangeRate exchangeRate = entity.getExchangeRate() == null
                ? null
                : new ExchangeRate(
                        entity.getExchangeRate(),
                        CurrencyCode.of(entity.getSourceCurrency()),
                        CurrencyCode.of(entity.getDestinationCurrency()));

        Transfer transfer = Transfer.completed(
                TransferId.of(entity.getId()),
                AccountId.of(entity.getSourceAccountId()),
                AccountId.of(entity.getDestinationAccountId()),
                new Money(
                        entity.getSourceAmount(),
                        CurrencyCode.of(entity.getSourceCurrency())),
                new Money(
                        entity.getDestinationAmount(),
                        CurrencyCode.of(entity.getDestinationCurrency())),
                exchangeRate,
                entity.getCreatedAt(),
                entity.getIdempotencyKey());

        if (TransferStatus.valueOf(entity.getStatus()) == TransferStatus.FAILED) {
            throw new IllegalStateException("Failed transfer reconstruction is not supported");
        }
        return transfer;
    }
}
