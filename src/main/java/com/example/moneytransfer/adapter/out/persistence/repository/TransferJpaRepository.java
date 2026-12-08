package com.example.moneytransfer.adapter.out.persistence.repository;

import com.example.moneytransfer.adapter.out.persistence.entity.TransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TransferJpaRepository extends JpaRepository<TransferEntity, String> {

    Optional<TransferEntity> findByIdempotencyKey(String idempotencyKey);

    @Query("""
            select transfer from TransferEntity transfer
            where transfer.sourceAccountId = :sourceAccountId
              and transfer.status = 'COMPLETED'
              and transfer.createdAt >= :startInclusive
              and transfer.createdAt < :endExclusive
            """)
    List<TransferEntity> findSuccessfulInPeriod(
            @Param("sourceAccountId") String sourceAccountId,
            @Param("startInclusive") Instant startInclusive,
            @Param("endExclusive") Instant endExclusive);

    @Query("""
            select transfer from TransferEntity transfer
            where transfer.sourceAccountId = :accountId
               or transfer.destinationAccountId = :accountId
            order by transfer.createdAt desc
            """)
    List<TransferEntity> findByAccount(@Param("accountId") String accountId);
}
