package com.example.moneytransfer.domain.model;

import com.example.moneytransfer.domain.exception.InvalidAccountException;
import com.example.moneytransfer.domain.valueobject.UserId;

import java.util.Objects;

public class User {

    private final UserId id;
    private final String name;
    private final String email;

    public User(UserId id, String name, String email) {
        this.id = Objects.requireNonNull(id, "id is required");
        if (name == null || name.isBlank()) {
            throw new InvalidAccountException("User name is required");
        }
        if (email == null || email.isBlank()) {
            throw new InvalidAccountException("User email is required");
        }
        this.name = name.trim();
        this.email = email.trim();
    }

    public UserId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }
}
