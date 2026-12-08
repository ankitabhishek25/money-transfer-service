package com.example.moneytransfer.application.port.out;

import com.example.moneytransfer.domain.valueobject.CurrencyCode;
import com.example.moneytransfer.domain.valueobject.ExchangeRate;

public interface ExchangeRatePort {

    ExchangeRate getRate(CurrencyCode sourceCurrency, CurrencyCode destinationCurrency);
}
