package com.example.moneytransfer.application.port.in;

import com.example.moneytransfer.application.dto.AccountResult;
import com.example.moneytransfer.application.dto.CreateAccountCommand;

public interface CreateAccountUseCase {

    AccountResult create(CreateAccountCommand command);
}
