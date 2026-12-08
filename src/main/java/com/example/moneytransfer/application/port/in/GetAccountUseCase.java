package com.example.moneytransfer.application.port.in;

import com.example.moneytransfer.application.dto.AccountResult;

public interface GetAccountUseCase {

    AccountResult get(String accountId);

    java.math.BigDecimal getBalance(String accountId);
}
