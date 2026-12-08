package com.example.moneytransfer.integration;

import com.example.moneytransfer.MoneyTransferApplication;
import com.example.moneytransfer.adapter.out.persistence.entity.AccountEntity;
import com.example.moneytransfer.adapter.out.persistence.entity.TransferEntity;
import com.example.moneytransfer.adapter.out.persistence.entity.UserEntity;
import com.example.moneytransfer.adapter.out.persistence.repository.AccountJpaRepository;
import com.example.moneytransfer.adapter.out.persistence.repository.TransferJpaRepository;
import com.example.moneytransfer.adapter.out.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = MoneyTransferApplication.class)
@Testcontainers(disabledWithoutDocker = true)
class PersistenceIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("money_transfer")
                    .withUsername("money_transfer")
                    .withPassword("money_transfer");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired
    private UserJpaRepository users;

    @Autowired
    private AccountJpaRepository accounts;

    @Autowired
    private TransferJpaRepository transfers;

    @Test
    void persistsUserAccountAndTransfer() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        users.save(new UserEntity(
                userId,
                "Ada Lovelace",
                "ada-" + userId + "@example.com",
                now,
                now));

        AccountEntity source = accounts.save(new AccountEntity(
                "ACC-INT-1",
                userId,
                "EUR",
                new BigDecimal("500.00"),
                "UTC",
                now,
                now));
        AccountEntity destination = accounts.save(new AccountEntity(
                "ACC-INT-2",
                userId,
                "EUR",
                new BigDecimal("100.00"),
                "UTC",
                now,
                now));

        TransferEntity transfer = transfers.save(new TransferEntity(
                "TR-INT-1",
                source.getId(),
                destination.getId(),
                new BigDecimal("50.00"),
                "EUR",
                new BigDecimal("50.00"),
                "EUR",
                null,
                "COMPLETED",
                "idem-int-1",
                now));

        assertEquals("ACC-INT-1", source.getId());
        assertEquals(new BigDecimal("500.00"), accounts.findById("ACC-INT-1").orElseThrow().getBalance());
        assertTrue(transfers.findById(transfer.getId()).isPresent());
    }

    @Test
    void pessimisticLockQueryReturnsRequestedAccounts() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        users.save(new UserEntity(
                userId,
                "Grace Hopper",
                "grace-" + userId + "@example.com",
                now,
                now));
        accounts.save(new AccountEntity(
                "ACC-LOCK-1",
                userId,
                "EUR",
                new BigDecimal("100.00"),
                "UTC",
                now,
                now));
        accounts.save(new AccountEntity(
                "ACC-LOCK-2",
                userId,
                "EUR",
                new BigDecimal("100.00"),
                "UTC",
                now,
                now));

        var locked = accounts.findByIdInForUpdate(
                java.util.List.of("ACC-LOCK-2", "ACC-LOCK-1"));

        assertEquals(2, locked.size());
        assertEquals("ACC-LOCK-1", locked.get(0).getId());
        assertEquals("ACC-LOCK-2", locked.get(1).getId());
    }
}
