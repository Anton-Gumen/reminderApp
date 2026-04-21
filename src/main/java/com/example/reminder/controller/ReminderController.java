package com.example.reminder.controller;

import com.example.reminder.dto.request.CreateReminderRequest;
import com.example.reminder.dto.request.UpdateReminderRequest;
import com.example.reminder.dto.request.ReminderSearchRequest;
import com.example.reminder.dto.response.ReminderDTO;
import com.example.reminder.dto.response.PageResponse;
import com.example.reminder.entity.User;
import com.example.reminder.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reminders")
@RequiredArgsConstructor
@Slf4j
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReminderDTO createReminder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateReminderRequest request
    ) {
        log.info("POST /api/v1/reminders - Creating reminder for user: {}", user.getId());
        return reminderService.createReminder(user.getId(), request);
    }

    @PutMapping("/{reminderId}")
    public ReminderDTO updateReminder(
            @AuthenticationPrincipal User user,
            @PathVariable Long reminderId,
            @Valid @RequestBody UpdateReminderRequest request
    ) {
        log.info("PUT /api/v1/reminders/{} - Updating reminder for user: {}", reminderId, user.getId());
        return reminderService.updateReminder(reminderId, user.getId(), request);
    }

    @DeleteMapping("/{reminderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReminder(
            @AuthenticationPrincipal User user,
            @PathVariable Long reminderId
    ) {
        log.info("DELETE /api/v1/reminders/{} - Deleting reminder for user: {}", reminderId, user.getId());
        reminderService.deleteReminder(reminderId, user.getId());
    }

    @GetMapping("/{reminderId}")
    public ReminderDTO getReminder(
            @AuthenticationPrincipal User user,
            @PathVariable Long reminderId
    ) {
        log.info("GET /api/v1/reminders/{} - Getting reminder for user: {}", reminderId, user.getId());
        return reminderService.getReminderById(reminderId, user.getId());
    }

    @GetMapping
    public PageResponse<ReminderDTO> getUserReminders(
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 20, sort = "remindTime", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        log.info("GET /api/v1/reminders - Getting all reminders for user: {} with pagination: {}",
                user.getId(), pageable);
        Page<ReminderDTO> remindersPage = reminderService.getUserReminders(user.getId(), pageable);
        return PageResponse.from(remindersPage);
    }

    @GetMapping("/search")
    public PageResponse<ReminderDTO> searchReminders(
            @AuthenticationPrincipal User user,
            @ModelAttribute ReminderSearchRequest searchRequest,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("GET /api/v1/reminders/search - Searching reminders for user: {} with filters: {}",
                user.getId(), searchRequest);
        Page<ReminderDTO> remindersPage = reminderService.getRemindersWithFilters(
                user.getId(), searchRequest, pageable
        );
        return PageResponse.from(remindersPage);
    }
}