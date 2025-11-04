package com.urlshortener.service;

import com.urlshortener.model.User;
import com.urlshortener.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser() {
        return userRepository.createUser();
    }

    public Optional<User> getUser(UUID userId) {
        return userRepository.findById(userId);
    }

    public User getOrCreateUser(UUID userId) {
        return userRepository.getOrCreate(userId);
    }

    public boolean userOwnsShortCode(UUID userId, String shortCode) {
        return getUser(userId)
                .map(user -> user.ownsShortCode(shortCode))
                .orElse(false);
    }
}