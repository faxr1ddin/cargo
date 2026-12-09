package com.faxriddin.cargo.notification.sender;

public interface NotificationSender {
    void send(Long chatId, String text);
}