package com.example.moneytransfer.application.exception;

public class ResourceNotFoundException extends ApplicationException {

    public ResourceNotFoundException(String resource, String id) {
        super(resource + " not found: " + id);
    }
}
