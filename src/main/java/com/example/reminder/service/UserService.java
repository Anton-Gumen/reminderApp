package com.example.reminder.service;

import com.example.reminder.entity.User;
import com.example.reminder.exception.ResourceNotFoundException;
import com.example.reminder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    public User getUserById(Long userId) {
        log.debug("Getting user by id: {}", userId);
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    public User getUserByUsername(String username) {
        log.debug("Getting user by username: {}", username);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }

    public User getUserByEmail(String email) {
        log.debug("Getting user by email: {}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Transactional
    public void updateTelegramUsername(Long userId, String telegramUsername) {
        log.info("Updating telegram username for user: {}", userId);
        User user = getUserById(userId);
        user.setTelegramUsername(telegramUsername);
        userRepository.save(user);
        log.debug("Telegram username updated for user: {}", userId);
    }


    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public User createUser(String username, String email, String password) {
        log.info("Creating new user: {}", username);

        User user = User.builder()
                .username(username)
                .email(email)
                .password(password)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        log.debug("User created with id: {}", savedUser.getId());

        return savedUser;
    }

    @Transactional
    public User updateUserProfile(Long userId, String email, String telegramUsername) {
        log.info("Updating profile for user: {}", userId);
        User user = getUserById(userId);

        if (email != null && !email.isEmpty()) {
            user.setEmail(email);
        }

        if (telegramUsername != null) {
            user.setTelegramUsername(telegramUsername);
        }

        User updatedUser = userRepository.save(user);
        log.debug("User profile updated for id: {}", userId);

        return updatedUser;
    }
}
