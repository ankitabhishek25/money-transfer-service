package com.example.moneytransfer.domain.exception;

public class TransferLimitExceededException extends DomainException {

    public TransferLimitExceededException(String message) {
        super(message);
    }
}
