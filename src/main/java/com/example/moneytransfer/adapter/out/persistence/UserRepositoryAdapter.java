package com.example.moneytransfer.adapter.out.persistence;

import com.example.moneytransfer.adapter.out.persistence.entity.UserEntity;
import com.example.moneytransfer.adapter.out.persistence.mapper.PersistenceMapper;
import com.example.moneytransfer.adapter.out.persistence.repository.UserJpaRepository;
import com.example.moneytransfer.application.port.out.UserRepositoryPort;
import com.example.moneytransfer.domain.model.User;
import com.example.moneytransfer.domain.valueobject.UserId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository users;
    private final PersistenceMapper mapper;

    public UserRepositoryAdapter(UserJpaRepository users, PersistenceMapper mapper) {
        this.users = users;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        UserEntity entity = users.findById(user.id().value())
                .orElseGet(() -> mapper.toUserEntity(user));
        if (entity.getName() != null) {
            entity.setName(user.name());
            entity.setEmail(user.email());
            entity.setUpdatedAt(java.time.Instant.now());
        }
        return mapper.toUser(users.save(entity));
    }

    @Override
    public Optional<User> findById(UserId id) {
        return users.findById(id.value()).map(mapper::toUser);
    }

    @Override
    public boolean existsByEmail(String email) {
        return users.existsByEmail(email);
    }
}
