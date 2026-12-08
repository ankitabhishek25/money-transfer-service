package com.example.moneytransfer.domain.exception;

public class InvalidTransferException extends DomainException {

    public InvalidTransferException(String message) {
        super(message);
    }
}
