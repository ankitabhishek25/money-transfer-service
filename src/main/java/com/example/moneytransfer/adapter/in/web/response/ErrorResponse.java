package com.example.moneytransfer.adapter.in.web.response;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        String traceId,
        int status,
        String message,
        Instant timestamp,
        Map<String, String> fieldErrors) {
}
