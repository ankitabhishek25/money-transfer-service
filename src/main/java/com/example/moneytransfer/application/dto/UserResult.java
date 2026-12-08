package com.example.moneytransfer.application.dto;

import java.util.UUID;

public record UserResult(UUID id, String name, String email) {
}
