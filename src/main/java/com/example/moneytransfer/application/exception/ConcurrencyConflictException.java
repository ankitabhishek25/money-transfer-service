package com.example.moneytransfer.application.exception;

public class ConcurrencyConflictException extends ApplicationException {

    public ConcurrencyConflictException(String message) {
        super(message);
    }
}
