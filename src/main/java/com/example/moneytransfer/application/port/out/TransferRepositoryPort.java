package com.example.moneytransfer.application.port.out;

import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.TransferId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TransferRepositoryPort {

    Transfer save(Transfer transfer);

    Optional<Transfer> findById(TransferId id);

    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);

    List<Transfer> findSuccessfulBySourceAccountAndPeriod(
            AccountId sourceAccountId,
            Instant startInclusive,
            Instant endExclusive);

    List<Transfer> findByAccount(AccountId accountId);
}
