package com.example.moneytransfer.adapter.in.web.controller;

import com.example.moneytransfer.adapter.in.web.request.CreateUserRequest;
import com.example.moneytransfer.adapter.in.web.response.UserResponse;
import com.example.moneytransfer.application.dto.CreateUserCommand;
import com.example.moneytransfer.application.dto.UserResult;
import com.example.moneytransfer.application.port.in.CreateUserUseCase;
import com.example.moneytransfer.application.port.in.GetUserUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final CreateUserUseCase createUser;
    private final GetUserUseCase getUser;

    public UserController(CreateUserUseCase createUser, GetUserUseCase getUser) {
        this.createUser = createUser;
        this.getUser = getUser;
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResult result = createUser.create(
                new CreateUserCommand(request.name(), request.email()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(result));
    }

    @GetMapping("/{userId}")
    public UserResponse get(@PathVariable UUID userId) {
        return toResponse(getUser.get(userId));
    }

    private UserResponse toResponse(UserResult result) {
        return new UserResponse(result.id(), result.name(), result.email());
    }
}
