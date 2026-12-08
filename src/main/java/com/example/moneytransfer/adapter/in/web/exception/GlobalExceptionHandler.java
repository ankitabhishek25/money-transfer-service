package com.example.moneytransfer.adapter.in.web.exception;

import com.example.moneytransfer.adapter.in.web.response.ErrorResponse;
import com.example.moneytransfer.application.exception.ApplicationException;
import com.example.moneytransfer.application.exception.ConcurrencyConflictException;
import com.example.moneytransfer.application.exception.DuplicateResourceException;
import com.example.moneytransfer.application.exception.ExchangeRateUnavailableException;
import com.example.moneytransfer.application.exception.ResourceNotFoundException;
import com.example.moneytransfer.common.TraceContext;
import com.example.moneytransfer.domain.exception.DomainException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final TraceContext traceContext;

    public GlobalExceptionHandler(TraceContext traceContext) {
        this.traceContext = traceContext;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException exception) {
        log.info("Resource not found: {}", exception.getMessage());
        return error(HttpStatus.NOT_FOUND, exception.getMessage(), null);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException exception) {
        log.info("Duplicate resource rejected");
        return error(HttpStatus.CONFLICT, exception.getMessage(), null);
    }

    @ExceptionHandler(ConcurrencyConflictException.class)
    public ResponseEntity<ErrorResponse> handleConcurrency(ConcurrencyConflictException exception) {
        log.warn("Concurrency conflict");
        return error(HttpStatus.CONFLICT, exception.getMessage(), null);
    }

    @ExceptionHandler({
            PessimisticLockingFailureException.class,
            OptimisticLockingFailureException.class,
            org.springframework.orm.ObjectOptimisticLockingFailureException.class
    })
    public ResponseEntity<ErrorResponse> handleLocking(RuntimeException exception) {
        log.warn("Database concurrency conflict");
        return error(HttpStatus.CONFLICT, "The resource changed concurrently; retry the request", null);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomain(DomainException exception) {
        log.info("Domain validation rejected request");
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), null);
    }

    @ExceptionHandler(ExchangeRateUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleExchangeUnavailable(
            ExchangeRateUnavailableException exception) {
        log.warn("Exchange-rate service unavailable");
        return error(HttpStatus.BAD_GATEWAY, "Exchange-rate service unavailable", null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException exception) {
        log.warn("Database constraint violation");
        return error(HttpStatus.CONFLICT, "The resource conflicts with existing data", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.put(error.getField(), error.getDefaultMessage()));
        return error(HttpStatus.BAD_REQUEST, "Request validation failed", fieldErrors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation ->
                fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage()));
        return error(HttpStatus.BAD_REQUEST, "Request validation failed", fieldErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException exception) {
        return error(HttpStatus.BAD_REQUEST, "Malformed request body", null);
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplication(ApplicationException exception) {
        log.warn("Application request rejected");
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception) {
        log.error("Unexpected request failure", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", null);
    }

    private ResponseEntity<ErrorResponse> error(
            HttpStatus status,
            String message,
            Map<String, String> fieldErrors) {
        String traceId = traceContext.currentTraceId();
        ErrorResponse body = new ErrorResponse(
                traceId,
                status.value(),
                message,
                Instant.now(),
                fieldErrors);
        return ResponseEntity.status(status)
                .header(TraceContext.TRACE_ID_HEADER, traceId)
                .body(body);
    }
}
