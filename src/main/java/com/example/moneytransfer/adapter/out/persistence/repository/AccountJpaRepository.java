package com.example.moneytransfer.adapter.out.persistence.repository;

import com.example.moneytransfer.adapter.out.persistence.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from AccountEntity account where account.id in :ids order by account.id")
    List<AccountEntity> findByIdInForUpdate(@Param("ids") List<String> ids);
}
