package com.example.reminder.service;

import com.example.reminder.dto.request.CreateReminderRequest;
import com.example.reminder.dto.response.ReminderDTO;
import com.example.reminder.entity.Reminder;
import com.example.reminder.entity.User;
import com.example.reminder.exception.ResourceNotFoundException;
import com.example.reminder.mapper.ReminderMapper;
import com.example.reminder.repository.ReminderRepository;
import com.example.reminder.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock
    private ReminderRepository reminderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReminderMapper reminderMapper;

    @InjectMocks
    private ReminderService reminderService;

    private User testUser;
    private Reminder testReminder;
    private CreateReminderRequest createRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .build();

        testReminder = Reminder.builder()
                .id(1L)
                .title("Test Reminder")
                .description("Test Description")
                .remindTime(LocalDateTime.now().plusHours(1))
                .user(testUser)
                .build();

        createRequest = CreateReminderRequest.builder()
                .title("Test Reminder")
                .description("Test Description")
                .remindTime(LocalDateTime.now().plusHours(1))
                .build();
    }

    @Test
    void createReminder_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(reminderMapper.toEntity(createRequest)).thenReturn(testReminder);
        when(reminderRepository.save(any(Reminder.class))).thenReturn(testReminder);
        when(reminderMapper.toDto(any(Reminder.class))).thenReturn(ReminderDTO.builder().id(1L).build());

        ReminderDTO result = reminderService.createReminder(1L, createRequest);

        assertThat(result).isNotNull();
        verify(reminderRepository).save(any(Reminder.class));
    }

    @Test
    void createReminder_UserNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reminderService.createReminder(1L, createRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void deleteReminder_Success() {
        when(reminderRepository.findById(1L)).thenReturn(Optional.of(testReminder));

        reminderService.deleteReminder(1L, 1L);

        verify(reminderRepository).delete(testReminder);
    }
}