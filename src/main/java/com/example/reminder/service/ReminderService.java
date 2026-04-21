package com.example.reminder.service;

import com.example.reminder.dto.request.CreateReminderRequest;
import com.example.reminder.dto.request.ReminderSearchRequest;
import com.example.reminder.dto.request.UpdateReminderRequest;
import com.example.reminder.dto.response.ReminderDTO;
import com.example.reminder.entity.Reminder;
import com.example.reminder.entity.User;
import com.example.reminder.exception.AccessDeniedException;
import com.example.reminder.exception.ResourceNotFoundException;
import com.example.reminder.mapper.ReminderMapper;
import com.example.reminder.repository.ReminderRepository;
import com.example.reminder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderService {

    private final ReminderRepository reminderRepository;

    private final UserRepository userRepository;

    private final ReminderMapper reminderMapper;

    @Transactional
    public ReminderDTO createReminder(Long userId, CreateReminderRequest request) {

        log.info("Creating reminder for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Reminder reminder = reminderMapper.toEntity(request);
        reminder.setUser(user);
        reminder.setStatus(Reminder.ReminderStatus.ACTIVE);
        Reminder savedReminder = reminderRepository.save(reminder);

        log.debug("Reminder created with id: {}", savedReminder.getId());

        return reminderMapper.toDto(savedReminder);

    }

    @Transactional
    public ReminderDTO updateReminder(Long reminderId, Long userId, UpdateReminderRequest request) {

        log.info("Updating reminder with id: {} for user: {}", reminderId, userId);

        Reminder reminder = getReminderByIdAndUserId(reminderId, userId);
        reminderMapper.updateEntity(reminder, request);
        Reminder updatedReminder = reminderRepository.save(reminder);

        log.debug("Reminder updated: {}", updatedReminder.getId());

        return reminderMapper.toDto(updatedReminder);

    }

    @Transactional
    public void deleteReminder(Long reminderId, Long userId) {

        log.info("Deleting reminder with id: {} for user: {}", reminderId, userId);

        Reminder reminder = getReminderByIdAndUserId(reminderId, userId);
        reminderRepository.delete(reminder);

        log.debug("Reminder deleted: {}", reminderId);
    }

    public ReminderDTO getReminderById(Long reminderId, Long userId) {

        log.info("Getting reminder with id: {} for user: {}", reminderId, userId);

        Reminder reminder = getReminderByIdAndUserId(reminderId, userId);
        return reminderMapper.toDto(reminder);
    }

    private Reminder getReminderByIdAndUserId(Long reminderId, Long userId) {
        Reminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found with id: " + reminderId));

        if (!reminder.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to access this reminder");
        }

        return reminder;
    }

    public Page<ReminderDTO> getRemindersWithFilters(Long userId, ReminderSearchRequest searchRequest, Pageable pageable) {
        log.info("Getting reminders for user: {} with filters: {}", userId, searchRequest);

        // Проверяем существование пользователя
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Page<Reminder> remindersPage = reminderRepository.searchReminders(
                userId,
                searchRequest.getTitle(),
                searchRequest.getDescription(),
                searchRequest.getStartDate(),
                searchRequest.getEndDate(),
                pageable
        );

        return remindersPage.map(reminderMapper::toDto);
    }

    public Page<ReminderDTO> getUserReminders(Long userId, Pageable pageable) {
        log.info("Getting reminders for user: {} with pagination", userId);

        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Page<Reminder> remindersPage = reminderRepository.findByUserId(userId, pageable);

        return remindersPage.map(reminderMapper::toDto);
    }


}
