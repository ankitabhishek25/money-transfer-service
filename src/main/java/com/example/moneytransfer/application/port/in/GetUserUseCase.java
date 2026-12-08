package com.example.moneytransfer.application.port.in;

import com.example.moneytransfer.application.dto.UserResult;

import java.util.UUID;

public interface GetUserUseCase {

    UserResult get(UUID userId);
}
