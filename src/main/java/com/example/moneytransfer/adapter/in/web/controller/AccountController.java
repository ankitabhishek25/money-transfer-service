package com.example.moneytransfer.adapter.in.web.controller;

import com.example.moneytransfer.adapter.in.web.request.CreateAccountRequest;
import com.example.moneytransfer.adapter.in.web.response.AccountResponse;
import com.example.moneytransfer.adapter.in.web.response.BalanceResponse;
import com.example.moneytransfer.application.dto.AccountResult;
import com.example.moneytransfer.application.dto.CreateAccountCommand;
import com.example.moneytransfer.application.port.in.CreateAccountUseCase;
import com.example.moneytransfer.application.port.in.GetAccountUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final CreateAccountUseCase createAccount;
    private final GetAccountUseCase getAccount;

    public AccountController(CreateAccountUseCase createAccount, GetAccountUseCase getAccount) {
        this.createAccount = createAccount;
        this.getAccount = getAccount;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        AccountResult result = createAccount.create(
                new CreateAccountCommand(
                        request.userId(),
                        request.currency(),
                        request.initialBalance(),
                        request.timezone()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(result));
    }

    @GetMapping("/{accountId}")
    public AccountResponse get(@PathVariable String accountId) {
        return toResponse(getAccount.get(accountId));
    }

    @GetMapping("/{accountId}/balance")
    public BalanceResponse getBalance(@PathVariable String accountId) {
        return new BalanceResponse(accountId, getAccount.getBalance(accountId));
    }

    private AccountResponse toResponse(AccountResult result) {
        return new AccountResponse(
                result.id(),
                result.ownerId(),
                result.currency(),
                result.balance(),
                result.timezone());
    }
}
