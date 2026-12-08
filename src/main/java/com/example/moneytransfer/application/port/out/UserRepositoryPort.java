package com.example.moneytransfer.application.port.out;

import com.example.moneytransfer.domain.model.User;
import com.example.moneytransfer.domain.valueobject.UserId;

import java.util.Optional;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UserId id);

    boolean existsByEmail(String email);
}
