package com.example.moneytransfer.application.port.in;

import com.example.moneytransfer.application.dto.CreateUserCommand;
import com.example.moneytransfer.application.dto.UserResult;

public interface CreateUserUseCase {

    UserResult create(CreateUserCommand command);
}
