package com.example.moneytransfer.adapter.in.web.controller;

import com.example.moneytransfer.adapter.in.web.request.TransferRequest;
import com.example.moneytransfer.adapter.in.web.response.TransferResponse;
import com.example.moneytransfer.application.dto.TransferCommand;
import com.example.moneytransfer.application.dto.TransferResult;
import com.example.moneytransfer.application.port.in.TransferUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class TransferController {

    private final TransferUseCase transfers;

    public TransferController(TransferUseCase transfers) {
        this.transfers = transfers;
    }

    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> create(
            @Valid @RequestBody TransferRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        TransferResult result = transfers.transfer(
                new TransferCommand(
                        request.sourceAccountId(),
                        request.destinationAccountId(),
                        request.amount(),
                        idempotencyKey));
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.LOCATION, "/api/v1/transfers/" + result.id())
                .body(toResponse(result));
    }

    @GetMapping("/transfers/{transferId}")
    public TransferResponse get(@PathVariable String transferId) {
        return toResponse(transfers.get(transferId));
    }

    @GetMapping("/accounts/{accountId}/transfers")
    public List<TransferResponse> listForAccount(@PathVariable String accountId) {
        return transfers.listForAccount(accountId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TransferResponse toResponse(TransferResult result) {
        return new TransferResponse(
                result.id(),
                result.sourceAccountId(),
                result.destinationAccountId(),
                result.sourceAmount(),
                result.sourceCurrency(),
                result.destinationAmount(),
                result.destinationCurrency(),
                result.exchangeRate(),
                result.status(),
                result.createdAt());
    }
}
