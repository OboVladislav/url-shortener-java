package com.urlshortener.service;

import com.urlshortener.model.User;
import com.urlshortener.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {
    private UserService userService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        userService = new UserService(userRepository);
    }

    @Test
    void testCreateUser() {
        // When
        User user = userService.createUser();

        // Then
        assertNotNull(user);
        assertNotNull(user.getId());
        assertTrue(user.getShortCodes().isEmpty());
    }

    @Test
    void testGetUser_Exists() {
        // Given
        User createdUser = userService.createUser();
        UUID userId = createdUser.getId();

        // When
        Optional<User> foundUser = userService.getUser(userId);

        // Then
        assertTrue(foundUser.isPresent());
        assertEquals(userId, foundUser.get().getId());
    }

    @Test
    void testGetUser_NotExists() {
        // When
        Optional<User> foundUser = userService.getUser(UUID.randomUUID());

        // Then
        assertFalse(foundUser.isPresent());
    }

    @Test
    void testGetOrCreateUser_Exists() {
        // Given
        User existingUser = userService.createUser();
        UUID existingUserId = existingUser.getId();

        // When
        User result = userService.getOrCreateUser(existingUserId);

        // Then
        assertEquals(existingUserId, result.getId());
    }

    @Test
    void testGetOrCreateUser_NotExists() {
        // Given
        UUID newUserId = UUID.randomUUID();

        // When
        User result = userService.getOrCreateUser(newUserId);

        // Then
        assertNotNull(result);
        assertEquals(newUserId, result.getId());
    }

    @Test
    void testUserOwnsShortCode_True() {
        // Given
        User user = userService.createUser();
        user.addShortCode("test123");

        // When
        boolean result = userService.userOwnsShortCode(user.getId(), "test123");

        // Then
        assertTrue(result);
    }

    @Test
    void testUserOwnsShortCode_False() {
        // Given
        User user = userService.createUser();

        // When
        boolean result = userService.userOwnsShortCode(user.getId(), "nonexistent");

        // Then
        assertFalse(result);
    }

    @Test
    void testUserOwnsShortCode_UserNotExists() {
        // When
        boolean result = userService.userOwnsShortCode(UUID.randomUUID(), "test123");

        // Then
        assertFalse(result);
    }

    @Test
    void testMultipleUsers() {
        // Given
        User user1 = userService.createUser();
        User user2 = userService.createUser();

        // When & Then
        assertNotEquals(user1.getId(), user2.getId());

        Optional<User> foundUser1 = userService.getUser(user1.getId());
        Optional<User> foundUser2 = userService.getUser(user2.getId());

        assertTrue(foundUser1.isPresent());
        assertTrue(foundUser2.isPresent());
        assertEquals(user1.getId(), foundUser1.get().getId());
        assertEquals(user2.getId(), foundUser2.get().getId());
    }
}