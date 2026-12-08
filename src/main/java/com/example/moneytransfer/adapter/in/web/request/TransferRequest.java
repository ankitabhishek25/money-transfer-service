package com.example.moneytransfer.adapter.in.web.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank @Size(max = 40) String sourceAccountId,
        @NotBlank @Size(max = 40) String destinationAccountId,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) BigDecimal amount) {
}
