package com.example.moneytransfer.domain.exception;

public class InvalidAccountException extends DomainException {

    public InvalidAccountException(String message) {
        super(message);
    }
}
