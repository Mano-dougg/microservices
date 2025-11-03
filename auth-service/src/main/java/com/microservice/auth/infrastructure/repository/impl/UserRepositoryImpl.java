package com.microservice.auth.repository.impl;

import java.util.Optional;
import java.util.UUID;

import com.microservice.auth.domain.model.User;
import com.microservice.auth.repository.interfaces.IUserRepository;

public class UserRepositoryImpl implements IUserRepository {

    private UserRepositoryJpa userRepository;

    public UserRepositoryImpl(UserRepositoryJpa userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void save(User user) {
        userRepository.save(user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        User user = userRepository.findByEmail(email);
        return Optional.ofNullable(user);
    }

    @Override
    public void update(User user) {
        userRepository.save(user);
    }

    @Override
    public void deleteById(UUID id) {
        userRepository.deleteById(id);
    }
}
