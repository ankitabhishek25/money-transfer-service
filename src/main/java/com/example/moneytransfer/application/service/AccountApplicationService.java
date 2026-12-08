package com.example.moneytransfer.application.service;

import com.example.moneytransfer.application.dto.AccountResult;
import com.example.moneytransfer.application.dto.CreateAccountCommand;
import com.example.moneytransfer.application.exception.ResourceNotFoundException;
import com.example.moneytransfer.application.port.in.CreateAccountUseCase;
import com.example.moneytransfer.application.port.in.GetAccountUseCase;
import com.example.moneytransfer.application.port.out.AccountRepositoryPort;
import com.example.moneytransfer.application.port.out.IdGeneratorPort;
import com.example.moneytransfer.application.port.out.UserRepositoryPort;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.UserId;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.ZoneId;

@Service
public class AccountApplicationService implements CreateAccountUseCase, GetAccountUseCase {

    private final AccountRepositoryPort accounts;
    private final UserRepositoryPort users;
    private final IdGeneratorPort ids;

    public AccountApplicationService(
            AccountRepositoryPort accounts,
            UserRepositoryPort users,
            IdGeneratorPort ids) {
        this.accounts = accounts;
        this.users = users;
        this.ids = ids;
    }

    @Override
    public AccountResult create(CreateAccountCommand command) {
        UserId ownerId = new UserId(command.userId());
        if (users.findById(ownerId).isEmpty()) {
            throw new ResourceNotFoundException("User", command.userId().toString());
        }

        Account account = new Account(
                AccountId.of(ids.accountId()),
                ownerId,
                new Money(command.initialBalance(), CurrencyCode.of(command.currency())),
                ZoneId.of(command.timezone() == null ? "UTC" : command.timezone()));
        return toResult(accounts.save(account));
    }

    @Override
    public AccountResult get(String accountId) {
        Account account = accounts.findById(AccountId.of(accountId))
                .orElseThrow(() -> new ResourceNotFoundException("Account", accountId));
        return toResult(account);
    }

    @Override
    public BigDecimal getBalance(String accountId) {
        return get(accountId).balance();
    }

    private AccountResult toResult(Account account) {
        return new AccountResult(
                account.id().value(),
                account.ownerId().value(),
                account.currency().value(),
                account.balance().amount(),
                account.businessTimezone().getId());
    }
}
