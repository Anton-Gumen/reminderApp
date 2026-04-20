package com.example.reminder.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramService {

    private final RestTemplate restTemplate;

    @Value("${telegram.bot.token:}")
    private String botToken;

    @Value("${telegram.bot.api-url:https://api.telegram.org/bot}")
    private String apiUrl;

    @Value("${notification.telegram.enabled:true}")
    private boolean telegramEnabled;

    public void sendMessage(String chatId, String message) {
        if (!telegramEnabled) {
            log.info("Telegram notifications are disabled");
            return;
        }

        if (botToken == null || botToken.isBlank()) {
            log.warn("Telegram bot token is not configured");
            return;
        }

        if (chatId == null || chatId.isBlank()) {
            log.warn("Cannot send telegram message: chatId is null or empty");
            return;
        }

        try {
            String url = apiUrl + botToken + "/sendMessage";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = new HashMap<>();
            body.put("chat_id", chatId);
            body.put("text", message);
            body.put("parse_mode", "HTML");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            restTemplate.postForObject(url, entity, String.class);
            log.info("Telegram message sent to chatId: {}", chatId);
        } catch (Exception e) {
            log.error("Failed to send telegram message to chatId: {}", chatId, e);
        }
    }

    public void sendReminderNotification(String telegramUsername, String title, String description) {
        if (telegramUsername == null || telegramUsername.isBlank()) {
            log.debug("Telegram username not set, skipping notification");
            return;
        }

        String message = buildTelegramMessage(title, description);
        sendMessage(telegramUsername, message);
    }

    private String buildTelegramMessage(String title, String description) {
        StringBuilder message = new StringBuilder();
        message.append("🔔 <b>НАПОМИНАНИЕ</b>\n");
        message.append("━━━━━━━━━━━━━━━━━━━━━━━\n");
        message.append("📌 <b>Название:</b>\n").append(title).append("\n\n");

        if (description != null && !description.isBlank()) {
            message.append("📝 <b>Описание:</b>\n").append(description).append("\n\n");
        }

        message.append("━━━━━━━━━━━━━━━━━━━━━━━\n");
        message.append("⏰ Не забудьте выполнить!");

        return message.toString();
    }

    public boolean isTelegramConfigured() {
        return telegramEnabled && botToken != null && !botToken.isBlank();
    }
}