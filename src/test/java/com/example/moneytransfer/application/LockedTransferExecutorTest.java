package com.example.moneytransfer.application;

import com.example.moneytransfer.application.exception.ResourceNotFoundException;
import com.example.moneytransfer.application.port.out.AccountRepositoryPort;
import com.example.moneytransfer.application.port.out.ClockPort;
import com.example.moneytransfer.application.port.out.IdGeneratorPort;
import com.example.moneytransfer.application.port.out.TransferRepositoryPort;
import com.example.moneytransfer.application.service.LockedTransferExecutor;
import com.example.moneytransfer.domain.exception.InsufficientFundsException;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.policy.TransferPolicy;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LockedTransferExecutorTest {

    private AccountRepositoryPort accounts;
    private TransferRepositoryPort transfers;
    private IdGeneratorPort ids;
    private LockedTransferExecutor executor;
    private Account source;
    private Account destination;

    @BeforeEach
    void setUp() {
        accounts = mock(AccountRepositoryPort.class);
        transfers = mock(TransferRepositoryPort.class);
        ids = mock(IdGeneratorPort.class);
        ClockPort clock = () -> Instant.parse("2026-12-08T10:00:00Z");
        executor = new LockedTransferExecutor(
                accounts,
                transfers,
                clock,
                ids,
                new TransferPolicy());
        source = new Account(
                AccountId.of("ACC-1"),
                UserId.random(),
                Money.of("50", "EUR"),
                ZoneId.of("UTC"));
        destination = new Account(
                AccountId.of("ACC-2"),
                UserId.random(),
                Money.of("100", "EUR"),
                ZoneId.of("UTC"));
    }

    @Test
    void insufficientFundsMakesNoBalanceOrHistoryChanges() {
        when(accounts.findByIdForUpdate(any())).thenReturn(List.of(source, destination));
        when(transfers.findSuccessfulBySourceAccountAndPeriod(any(), any(), any()))
                .thenReturn(List.of());

        assertThrows(InsufficientFundsException.class,
                () -> executor.execute(
                        source.id(),
                        destination.id(),
                        Money.of("100", "EUR"),
                        null,
                        null));

        assertEquals(Money.of("50", "EUR"), source.balance());
        assertEquals(Money.of("100", "EUR"), destination.balance());
        verify(accounts, never()).save(any());
        verify(transfers, never()).save(any(Transfer.class));
    }

    @Test
    void missingLockedAccountMakesNoChanges() {
        when(accounts.findByIdForUpdate(any())).thenReturn(List.of(source));

        assertThrows(ResourceNotFoundException.class,
                () -> executor.execute(
                        source.id(),
                        destination.id(),
                        Money.of("20", "EUR"),
                        null,
                        null));

        assertEquals(Money.of("50", "EUR"), source.balance());
        assertEquals(Money.of("100", "EUR"), destination.balance());
        verify(accounts, never()).save(any());
        verify(transfers, never()).save(any(Transfer.class));
    }

    @Test
    void successfulTransferDebitsCreditsAndPersistsTogether() {
        when(accounts.findByIdForUpdate(any())).thenReturn(List.of(source, destination));
        when(transfers.findSuccessfulBySourceAccountAndPeriod(any(), any(), any()))
                .thenReturn(List.of());
        when(ids.transferId()).thenReturn("TR-1");
        when(transfers.save(any(Transfer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = executor.execute(
                source.id(),
                destination.id(),
                Money.of("20", "EUR"),
                null,
                "idem-key");

        assertEquals(Money.of("30", "EUR"), source.balance());
        assertEquals(Money.of("120", "EUR"), destination.balance());
        verify(accounts).save(source);
        verify(accounts).save(destination);
        verify(transfers).save(any(Transfer.class));
        assertEquals("TR-1", result.id());
    }
}
