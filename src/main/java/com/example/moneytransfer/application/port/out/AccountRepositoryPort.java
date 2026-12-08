package com.example.moneytransfer.application.port.out;

import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.valueobject.AccountId;

import java.util.List;
import java.util.Optional;

public interface AccountRepositoryPort {

    Account save(Account account);

    Optional<Account> findById(AccountId id);

    List<Account> findByIdForUpdate(List<AccountId> ids);
}
