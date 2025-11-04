package com.urlshortener.repository;

import com.urlshortener.model.User;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {
    private final Map<UUID, User> users = new ConcurrentHashMap<>();

    public User createUser() {
        UUID userId = UUID.randomUUID();
        User user = new User(userId);
        users.put(userId, user);
        return user;
    }

    public Optional<User> findById(UUID userId) {
        return Optional.ofNullable(users.get(userId));
    }

    public User getOrCreate(UUID userId) {
        return users.computeIfAbsent(userId, User::new);
    }
}