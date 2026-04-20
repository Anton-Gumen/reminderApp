package com.example.reminder.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${notification.email.enabled:true}")
    private boolean emailEnabled;

    @Value("${notification.email.from:noreply@reminder.com}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Отправка уведомления о напоминании на email
     */
    public void sendReminderNotification(String toEmail, String title, String description) {
        if (!emailEnabled) {
            log.info("Email notifications are disabled");
            return;
        }

        if (toEmail == null || toEmail.isBlank()) {
            log.warn("Cannot send email: recipient email is null or empty");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("[Reminder App] 🔔 " + title);
            message.setText(buildEmailContent(title, description));

            mailSender.send(message);
            log.info("Email notification sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", toEmail, e);
        }
    }

    /**
     * Формирование текста письма
     */
    private String buildEmailContent(String title, String description) {
        StringBuilder content = new StringBuilder();
        content.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        content.append("🔔 НАПОМИНАНИЕ\n");
        content.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        content.append("📌 Название: ").append(title).append("\n\n");

        if (description != null && !description.isBlank()) {
            content.append("📝 Описание: \n").append(description).append("\n\n");
        }

        content.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        content.append("💡 Проверьте свои дела!\n");
        content.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        return content.toString();
    }
}