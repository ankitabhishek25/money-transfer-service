package com.example.moneytransfer.application.service;

import com.example.moneytransfer.application.dto.CreateUserCommand;
import com.example.moneytransfer.application.dto.UserResult;
import com.example.moneytransfer.application.exception.DuplicateResourceException;
import com.example.moneytransfer.application.exception.ResourceNotFoundException;
import com.example.moneytransfer.application.port.in.CreateUserUseCase;
import com.example.moneytransfer.application.port.in.GetUserUseCase;
import com.example.moneytransfer.application.port.out.UserRepositoryPort;
import com.example.moneytransfer.domain.model.User;
import com.example.moneytransfer.domain.valueobject.UserId;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserApplicationService implements CreateUserUseCase, GetUserUseCase {

    private final UserRepositoryPort users;

    public UserApplicationService(UserRepositoryPort users) {
        this.users = users;
    }

    @Override
    public UserResult create(CreateUserCommand command) {
        if (users.existsByEmail(command.email().trim())) {
            throw new DuplicateResourceException("A user with this email already exists");
        }
        User user = new User(UserId.random(), command.name(), command.email());
        return toResult(users.save(user));
    }

    @Override
    public UserResult get(UUID userId) {
        User user = users.findById(new UserId(userId))
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        return toResult(user);
    }

    private UserResult toResult(User user) {
        return new UserResult(user.id().value(), user.name(), user.email());
    }
}
