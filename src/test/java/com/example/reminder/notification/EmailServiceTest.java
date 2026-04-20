package com.example.reminder.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        // Включаем email уведомления для тестов
        ReflectionTestUtils.setField(emailService, "emailEnabled", true);
        ReflectionTestUtils.setField(emailService, "fromEmail", "test@reminder.com");
    }

    @Test
    void sendReminderNotification_SendsEmail() {
        // Act
        emailService.sendReminderNotification("test@example.com", "Test Title", "Test Description");

        // Assert
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendReminderNotification_InvalidEmail_DoesNotSend() {
        // Act - с null email
        emailService.sendReminderNotification(null, "Title", "Description");

        // Assert
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendReminderNotification_EmptyEmail_DoesNotSend() {
        // Act - с пустым email
        emailService.sendReminderNotification("", "Title", "Description");

        // Assert
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
}