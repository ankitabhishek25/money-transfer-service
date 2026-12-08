package com.example.moneytransfer.adapter.out.persistence;

import com.example.moneytransfer.adapter.out.persistence.entity.AccountEntity;
import com.example.moneytransfer.adapter.out.persistence.mapper.PersistenceMapper;
import com.example.moneytransfer.adapter.out.persistence.repository.AccountJpaRepository;
import com.example.moneytransfer.application.port.out.AccountRepositoryPort;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.valueobject.AccountId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AccountRepositoryAdapter implements AccountRepositoryPort {

    private final AccountJpaRepository accounts;
    private final PersistenceMapper mapper;

    public AccountRepositoryAdapter(AccountJpaRepository accounts, PersistenceMapper mapper) {
        this.accounts = accounts;
        this.mapper = mapper;
    }

    @Override
    public Account save(Account account) {
        AccountEntity entity = accounts.findById(account.id().value())
                .map(existing -> mapper.mergeAccount(existing, account))
                .orElseGet(() -> mapper.toAccountEntity(account));
        return mapper.toAccount(accounts.save(entity));
    }

    @Override
    public Optional<Account> findById(AccountId id) {
        return accounts.findById(id.value()).map(mapper::toAccount);
    }

    @Override
    public List<Account> findByIdForUpdate(List<AccountId> ids) {
        List<String> values = ids.stream().map(AccountId::value).toList();
        return accounts.findByIdInForUpdate(values).stream()
                .map(mapper::toAccount)
                .toList();
    }
}
