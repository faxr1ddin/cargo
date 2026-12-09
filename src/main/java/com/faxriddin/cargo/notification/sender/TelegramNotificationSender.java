package com.faxriddin.cargo.notification.sender;

import com.faxriddin.cargo.notification.telegram.TelegramApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TelegramNotificationSender implements NotificationSender {

    private final TelegramApi telegramApi;

    @Override
    public void send(Long chatId, String text) {
        if (!telegramApi.isEnabled()) {
            return;
        }
        try {
            telegramApi.sendMessage(chatId, text);
        } catch (Exception e) {
            log.warn("Telegram message to chat {} failed: {}", chatId, telegramApi.describe(e));
        }
    }
}