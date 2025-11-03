package com.microservice.auth.repository.interfaces;

import java.util.Optional;
import java.util.UUID;

import com.microservice.auth.domain.model.User;

public interface IUserRepository {
    void save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(String email);
    void update(User user);
    void deleteById(UUID id);
}
