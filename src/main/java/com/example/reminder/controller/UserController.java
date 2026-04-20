package com.example.reminder.controller;

import com.example.reminder.entity.User;
import com.example.reminder.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public User getProfile(@AuthenticationPrincipal User user) {
        log.info("GET /api/v1/users/profile - Getting profile for user: {}", user.getId());
        return userService.getUserById(user.getId());
    }

    @PutMapping("/profile/telegram")
    public void updateTelegramUsername(
            @AuthenticationPrincipal User user,
            @RequestParam String telegramUsername
    ) {
        log.info("PUT /api/v1/users/profile/telegram - Updating telegram for user: {}", user.getId());
        userService.updateTelegramUsername(user.getId(), telegramUsername);
    }
}
