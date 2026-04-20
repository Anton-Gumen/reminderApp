package com.example.reminder.notification;

import com.example.reminder.entity.Reminder;
import com.example.reminder.entity.Reminder.ReminderStatus;
import com.example.reminder.entity.User;
import com.example.reminder.repository.ReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduler {

    private final ReminderRepository reminderRepository;
    private final EmailService emailService;
    private final TelegramService telegramService;

    @Scheduled(cron = "0 * * * * ?")
    @Transactional
    public void checkAndSendNotifications() {
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("🔍 Checking reminders for notifications at: {}", LocalDateTime.now());
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        List<Reminder> reminders = reminderRepository.findByRemindTimeBeforeAndStatus(
                LocalDateTime.now(),
                ReminderStatus.ACTIVE
        );

        if (reminders.isEmpty()) {
            log.info("No reminders to send at this time");
            return;
        }

        log.info("Found {} reminders to process", reminders.size());

        int successCount = 0;
        int failCount = 0;

        for (Reminder reminder : reminders) {
            boolean sent = processReminder(reminder);
            if (sent) {
                successCount++;
                reminder.setStatus(ReminderStatus.SENT);
            } else {
                failCount++;
            }
        }

        reminderRepository.saveAll(reminders);

        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("📊 Notification summary: Sent={}, Failed={}", successCount, failCount);
        log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private boolean processReminder(Reminder reminder) {
        User user = reminder.getUser();
        log.info("Processing reminder '{}' (ID: {}) for user: {}",
                reminder.getTitle(), reminder.getId(), user.getUsername());

        boolean emailSent = false;
        boolean telegramSent = false;

        if (user.getEmail() != null && !user.getEmail().isBlank()) {
            try {
                emailService.sendReminderNotification(
                        user.getEmail(),
                        reminder.getTitle(),
                        reminder.getDescription()
                );
                emailSent = true;
                log.debug("Email sent to: {}", user.getEmail());
            } catch (Exception e) {
                log.error("Failed to send email to: {}", user.getEmail(), e);
            }
        } else {
            log.warn("User {} has no email configured", user.getUsername());
        }

        if (user.getTelegramUsername() != null && !user.getTelegramUsername().isBlank()) {
            try {
                telegramService.sendReminderNotification(
                        user.getTelegramUsername(),
                        reminder.getTitle(),
                        reminder.getDescription()
                );
                telegramSent = true;
                log.debug("Telegram notification sent to: @{}", user.getTelegramUsername());
            } catch (Exception e) {
                log.error("Failed to send telegram to: @{}", user.getTelegramUsername(), e);
            }
        } else {
            log.debug("User {} has no telegram username configured", user.getUsername());
        }

        return emailSent || telegramSent;
    }

    public void testScheduler() {
        log.debug("⏰ Scheduler heartbeat test at: {}", LocalDateTime.now());
    }
}