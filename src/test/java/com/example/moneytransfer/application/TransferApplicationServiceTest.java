package com.example.moneytransfer.application;

import com.example.moneytransfer.application.dto.TransferCommand;
import com.example.moneytransfer.application.dto.TransferResult;
import com.example.moneytransfer.application.exception.DuplicateResourceException;
import com.example.moneytransfer.application.exception.ExchangeRateUnavailableException;
import com.example.moneytransfer.application.exception.ResourceNotFoundException;
import com.example.moneytransfer.application.port.out.AccountRepositoryPort;
import com.example.moneytransfer.application.port.out.ClockPort;
import com.example.moneytransfer.application.port.out.ExchangeRatePort;
import com.example.moneytransfer.application.port.out.IdGeneratorPort;
import com.example.moneytransfer.application.port.out.TransferRepositoryPort;
import com.example.moneytransfer.application.service.TransferApplicationService;
import com.example.moneytransfer.application.service.LockedTransferExecutor;
import com.example.moneytransfer.domain.exception.InvalidMoneyException;
import com.example.moneytransfer.domain.exception.TransferLimitExceededException;
import com.example.moneytransfer.domain.model.Account;
import com.example.moneytransfer.domain.model.Transfer;
import com.example.moneytransfer.domain.policy.TransferPolicy;
import com.example.moneytransfer.domain.valueobject.AccountId;
import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import com.example.moneytransfer.domain.valueobject.ExchangeRate;
import com.example.moneytransfer.domain.valueobject.Money;
import com.example.moneytransfer.domain.valueobject.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyList;

class TransferApplicationServiceTest {

    private AccountRepositoryPort accounts;
    private TransferRepositoryPort transfers;
    private ExchangeRatePort exchangeRates;
    private ClockPort clock;
    private IdGeneratorPort ids;
    private TransferApplicationService service;
    private Account source;
    private Account destination;

    @BeforeEach
    void setUp() {
        accounts = mock(AccountRepositoryPort.class);
        transfers = mock(TransferRepositoryPort.class);
        exchangeRates = mock(ExchangeRatePort.class);
        clock = mock(ClockPort.class);
        ids = mock(IdGeneratorPort.class);
        service = new TransferApplicationService(
                accounts,
                transfers,
                exchangeRates,
                new LockedTransferExecutor(
                        accounts,
                        transfers,
                        clock,
                        ids,
                        new TransferPolicy()));

        source = new Account(
                AccountId.of("ACC-1"),
                UserId.random(),
                Money.of("5000", "EUR"),
                ZoneId.of("UTC"));
        destination = new Account(
                AccountId.of("ACC-2"),
                UserId.random(),
                Money.of("1000", "EUR"),
                ZoneId.of("UTC"));
        when(clock.now()).thenReturn(Instant.parse("2026-12-08T10:00:00Z"));
        when(ids.transferId()).thenReturn("TR-1");
    }

    @Test
    void sameCurrencyTransferDoesNotCallExchangeApi() {
        when(transfers.findByIdempotencyKey(any())).thenReturn(Optional.empty());
        when(accounts.findById(AccountId.of("ACC-1"))).thenReturn(Optional.of(source));
        when(accounts.findById(AccountId.of("ACC-2"))).thenReturn(Optional.of(destination));
        when(accounts.findByIdForUpdate(anyList())).thenReturn(List.of(source, destination));
        when(transfers.findSuccessfulBySourceAccountAndPeriod(any(), any(), any())).thenReturn(List.of());
        when(transfers.save(any(Transfer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransferResult result = service.transfer(
                new TransferCommand("ACC-1", "ACC-2", new BigDecimal("200"), null));

        assertEquals(new BigDecimal("200.00"), result.sourceAmount());
        assertEquals(Money.of("4800", "EUR"), source.balance());
        assertEquals(Money.of("1200", "EUR"), destination.balance());
        verify(exchangeRates, never()).getRate(any(), any());
    }

    @Test
    void exchangeFailureRejectsWithoutAccountChanges() {
        Account usdDestination = new Account(
                AccountId.of("ACC-USD"),
                UserId.random(),
                Money.of("100", "USD"),
                ZoneId.of("UTC"));
        when(accounts.findById(AccountId.of("ACC-1"))).thenReturn(Optional.of(source));
        when(accounts.findById(AccountId.of("ACC-USD"))).thenReturn(Optional.of(usdDestination));
        when(exchangeRates.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD")))
                .thenThrow(new ExchangeRateUnavailableException("Exchange rate unavailable"));

        assertThrows(ExchangeRateUnavailableException.class,
                () -> service.transfer(
                        new TransferCommand("ACC-1", "ACC-USD", new BigDecimal("100"), null)));

        assertEquals(Money.of("5000", "EUR"), source.balance());
        assertEquals(Money.of("100", "USD"), usdDestination.balance());
        verify(accounts, never()).findByIdForUpdate(anyList());
        verify(transfers, never()).save(any());
    }

    @Test
    void insufficientDailyLimitDoesNotSaveOrChangeBalances() {
        Transfer successful = Transfer.completed(
                new com.example.moneytransfer.domain.valueobject.TransferId("TR-OLD"),
                source.id(),
                destination.id(),
                Money.of("2300", "EUR"),
                Money.of("2300", "EUR"),
                null,
                clock.now());
        when(accounts.findById(AccountId.of("ACC-1"))).thenReturn(Optional.of(source));
        when(accounts.findById(AccountId.of("ACC-2"))).thenReturn(Optional.of(destination));
        when(accounts.findByIdForUpdate(anyList())).thenReturn(List.of(source, destination));
        when(transfers.findSuccessfulBySourceAccountAndPeriod(any(), any(), any()))
                .thenReturn(List.of(successful));

        assertThrows(TransferLimitExceededException.class,
                () -> service.transfer(
                        new TransferCommand("ACC-1", "ACC-2", new BigDecimal("300"), null)));

        assertEquals(Money.of("5000", "EUR"), source.balance());
        assertEquals(Money.of("1000", "EUR"), destination.balance());
        verify(transfers, never()).save(any());
        verify(accounts, never()).save(any());
    }

    @Test
    void missingDestinationStopsBeforeExchangeCall() {
        when(accounts.findById(AccountId.of("ACC-1"))).thenReturn(Optional.of(source));
        when(accounts.findById(AccountId.of("ACC-404"))).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.transfer(
                        new TransferCommand("ACC-1", "ACC-404", new BigDecimal("100"), null)));

        verify(exchangeRates, never()).getRate(any(), any());
    }

    @Test
    void crossCurrencyTransferUsesConvertedDestinationAmount() {
        Account usdDestination = new Account(
                AccountId.of("ACC-USD"),
                UserId.random(),
                Money.of("100", "USD"),
                ZoneId.of("UTC"));
        ExchangeRate rate = new ExchangeRate(
                new BigDecimal("1.10"),
                CurrencyCode.of("EUR"),
                CurrencyCode.of("USD"));
        when(accounts.findById(AccountId.of("ACC-1"))).thenReturn(Optional.of(source));
        when(accounts.findById(AccountId.of("ACC-USD"))).thenReturn(Optional.of(usdDestination));
        when(exchangeRates.getRate(CurrencyCode.of("EUR"), CurrencyCode.of("USD"))).thenReturn(rate);
        when(accounts.findByIdForUpdate(anyList())).thenReturn(List.of(source, usdDestination));
        when(transfers.findSuccessfulBySourceAccountAndPeriod(any(), any(), any())).thenReturn(List.of());
        when(transfers.save(any(Transfer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransferResult result = service.transfer(
                new TransferCommand("ACC-1", "ACC-USD", new BigDecimal("100"), null));

        assertEquals(new BigDecimal("110.00"), result.destinationAmount());
        assertEquals(Money.of("4900", "EUR"), source.balance());
        assertEquals(Money.of("210.00", "USD"), usdDestination.balance());
    }

    @Test
    void processesTransferWhenIdempotencyKeyIsNew() {
        when(transfers.findByIdempotencyKey("KEY-NEW")).thenReturn(Optional.empty());
        when(accounts.findById(AccountId.of("ACC-1"))).thenReturn(Optional.of(source));
        when(accounts.findById(AccountId.of("ACC-2"))).thenReturn(Optional.of(destination));
        when(accounts.findByIdForUpdate(anyList())).thenReturn(List.of(source, destination));
        when(transfers.findSuccessfulBySourceAccountAndPeriod(any(), any(), any()))
                .thenReturn(List.of());
        when(transfers.save(any(Transfer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransferResult result = service.transfer(
                new TransferCommand("ACC-1", "ACC-2", new BigDecimal("100"), "KEY-NEW"));

        assertEquals("TR-1", result.id());
        verify(transfers).findByIdempotencyKey("KEY-NEW");
        verify(transfers).save(org.mockito.ArgumentMatchers.argThat(
                transfer -> "KEY-NEW".equals(transfer.idempotencyKey())));
    }

    @Test
    void identicalIdempotentRequestReturnsOriginalTransfer() {
        Transfer original = storedTransfer("ACC-1", "ACC-2", "100.00");
        when(transfers.findByIdempotencyKey("KEY-1")).thenReturn(Optional.of(original));

        TransferResult result = service.transfer(
                new TransferCommand("ACC-1", "ACC-2", new BigDecimal("100"), "KEY-1"));

        assertEquals("TR-ORIGINAL", result.id());
        verify(accounts, never()).findById(any());
        verify(accounts, never()).findByIdForUpdate(anyList());
        verify(transfers, never()).save(any());
    }

    @Test
    void rejectsIdempotencyKeyReusedWithDifferentSource() {
        when(transfers.findByIdempotencyKey("KEY-1"))
                .thenReturn(Optional.of(storedTransfer("ACC-1", "ACC-2", "100.00")));

        assertThrows(DuplicateResourceException.class,
                () -> service.transfer(new TransferCommand(
                        "ACC-3", "ACC-2", new BigDecimal("100"), "KEY-1")));
        verify(transfers, never()).save(any());
    }

    @Test
    void rejectsIdempotencyKeyReusedWithDifferentDestination() {
        when(transfers.findByIdempotencyKey("KEY-1"))
                .thenReturn(Optional.of(storedTransfer("ACC-1", "ACC-2", "100.00")));

        assertThrows(DuplicateResourceException.class,
                () -> service.transfer(new TransferCommand(
                        "ACC-1", "ACC-3", new BigDecimal("100"), "KEY-1")));
        verify(transfers, never()).save(any());
    }

    @Test
    void rejectsIdempotencyKeyReusedWithDifferentAmount() {
        when(transfers.findByIdempotencyKey("KEY-1"))
                .thenReturn(Optional.of(storedTransfer("ACC-1", "ACC-2", "100.00")));

        assertThrows(DuplicateResourceException.class,
                () -> service.transfer(new TransferCommand(
                        "ACC-1", "ACC-2", new BigDecimal("500"), "KEY-1")));
        verify(transfers, never()).save(any());
    }

    @Test
    void rejectsExcessPrecisionOnIdenticalIdempotentRequest() {
        when(transfers.findByIdempotencyKey("KEY-1"))
                .thenReturn(Optional.of(storedTransfer("ACC-1", "ACC-2", "100.00")));

        assertThrows(InvalidMoneyException.class,
                () -> service.transfer(new TransferCommand(
                        "ACC-1", "ACC-2", new BigDecimal("100.001"), "KEY-1")));
    }

    private Transfer storedTransfer(String sourceId, String destinationId, String amount) {
        return Transfer.completed(
                new com.example.moneytransfer.domain.valueobject.TransferId("TR-ORIGINAL"),
                AccountId.of(sourceId),
                AccountId.of(destinationId),
                Money.of(amount, "EUR"),
                Money.of(amount, "EUR"),
                null,
                Instant.parse("2026-12-08T10:00:00Z"),
                "KEY-1");
    }
}
