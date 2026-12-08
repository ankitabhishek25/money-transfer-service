package com.example.moneytransfer.application.dto;

import java.util.Objects;

public record CreateUserCommand(String name, String email) {

    public CreateUserCommand {
        Objects.requireNonNull(name, "name is required");
        Objects.requireNonNull(email, "email is required");
    }
}
