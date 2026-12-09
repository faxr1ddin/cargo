package com.faxriddin.cargo.notification.telegram;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TelegramBotPoller {

    private final TelegramApi telegramApi;
    private final BotCommandHandler commandHandler;

    private long offset = 0;

    @Scheduled(fixedDelay = 500)
    public void poll() {
        if (!telegramApi.isEnabled()) {
            return;
        }
        try {
            for (TelegramApi.Update update : telegramApi.getUpdates(offset)) {
                offset = update.updateId() + 1;
                if (update.message() != null && update.message().text() != null) {
                    commandHandler.handle(update.message().chat().id(), update.message().text());
                }
            }
        } catch (Exception e) {
            log.warn("Telegram polling failed: {}", telegramApi.describe(e));
            pause();
        }
    }

    private void pause() {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}