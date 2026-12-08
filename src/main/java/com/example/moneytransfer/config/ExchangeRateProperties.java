package com.example.moneytransfer.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "exchange-rate")
public record ExchangeRateProperties(
        @NotBlank String baseUrl,
        @Positive int timeoutMillis) {
}
