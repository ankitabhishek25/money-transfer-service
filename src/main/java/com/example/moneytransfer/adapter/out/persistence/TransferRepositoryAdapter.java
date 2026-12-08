package com.example.moneytransfer.adapter.out.persistence;

import com.example.moneytransfer.adapter.out.persistence.mapper.PersistenceMapper;
import com.example.moneytransfer.adapter.out.persistence.repository.TransferJpaRepository;
import com.example.moneytransfer.application.port.out.TransferRepositoryPort;
import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.TransferId;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class TransferRepositoryAdapter implements TransferRepositoryPort {

    private final TransferJpaRepository transfers;
    private final PersistenceMapper mapper;

    public TransferRepositoryAdapter(TransferJpaRepository transfers, PersistenceMapper mapper) {
        this.transfers = transfers;
        this.mapper = mapper;
    }

    @Override
    public Transfer save(Transfer transfer) {
        return mapper.toTransfer(transfers.save(mapper.toTransferEntity(transfer)));
    }

    @Override
    public Optional<Transfer> findById(TransferId id) {
        return transfers.findById(id.value()).map(mapper::toTransfer);
    }

    @Override
    public Optional<Transfer> findByIdempotencyKey(String idempotencyKey) {
        return transfers.findByIdempotencyKey(idempotencyKey).map(mapper::toTransfer);
    }

    @Override
    public List<Transfer> findSuccessfulBySourceAccountAndPeriod(
            AccountId sourceAccountId,
            Instant startInclusive,
            Instant endExclusive) {
        return transfers.findSuccessfulInPeriod(
                        sourceAccountId.value(),
                        startInclusive,
                        endExclusive)
                .stream()
                .map(mapper::toTransfer)
                .toList();
    }

    @Override
    public List<Transfer> findByAccount(AccountId accountId) {
        return transfers.findByAccount(accountId.value()).stream()
                .map(mapper::toTransfer)
                .toList();
    }
}
