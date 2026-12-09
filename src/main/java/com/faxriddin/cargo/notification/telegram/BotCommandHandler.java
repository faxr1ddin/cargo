package com.faxriddin.cargo.notification.telegram;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BotCommandHandler {

    private final TelegramClientService clientService;
    private final TelegramApi telegramApi;

    public void handle(long chatId, String text) {
        String reply;
        try {
            reply = reply(chatId, text.trim());
        } catch (Exception e) {
            log.warn("Bot command failed: {}", telegramApi.describe(e));
            reply = "Something went wrong. Please try again later.";
        }
        try {
            telegramApi.sendMessage(chatId, reply);
        } catch (Exception e) {
            log.warn("Bot reply to chat {} failed: {}", chatId, telegramApi.describe(e));
        }
    }

    private String reply(long chatId, String text) {
        if (text.equals("/start")) {
            return "Hello! Send your client code and your phone number, for example: C-1001 +998901234567";
        }
        if (text.equals("/my")) {
            return clientService.myShipments(chatId);
        }
        if (text.startsWith("/start ")) {
            text = text.substring(7).trim();
        }
        String[] parts = text.split("\\s+", 2);
        if (parts.length == 2 && parts[0].matches("(?i)c-\\d{1,10}")) {
            return clientService.link(chatId, parts[0], parts[1]);
        }
        return "I did not understand. Send /start to connect your account, or /my to see your shipments.";
    }
}
