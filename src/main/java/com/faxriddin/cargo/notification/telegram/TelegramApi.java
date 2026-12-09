package com.faxriddin.cargo.notification.telegram;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.faxriddin.cargo.security.jwt.TelegramProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class TelegramApi {

    private static final String BASE = "https://api.telegram.org/bot";

    private final String token;
    private final RestClient restClient;

    public TelegramApi(TelegramProperties properties) {
        this.token = properties.token() == null ? "" : properties.token();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(35));     // a bit longer than the 20 s long polling
        this.restClient = RestClient.builder().requestFactory(factory).build();

        if (token.isBlank()) {
            log.warn("Telegram bot is OFF: the environment variable TELEGRAM_BOT_TOKEN is not set");
        }
    }

    public boolean isEnabled() {
        return !token.isBlank();
    }

    public List<Update> getUpdates(long offset) {
        UpdatesResponse response = restClient.get().uri(URI.create(BASE + token + "/getUpdates?timeout=20&offset=" + offset)).retrieve().body(UpdatesResponse.class);
        return (response == null || response.result() == null) ? List.of() : response.result();
    }

    public void sendMessage(long chatId, String text) {
        restClient.post().uri(URI.create(BASE + token + "/sendMessage")).contentType(MediaType.APPLICATION_JSON).body(Map.of("chat_id", chatId, "text", text)).retrieve().toBodilessEntity();
    }

    public String describe(Exception e) {
        String message = String.valueOf(e.getMessage());
        return token.isBlank() ? message : message.replace(token, "***");
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UpdatesResponse(boolean ok, List<Update> result) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Update(@JsonProperty("update_id") long updateId, Message message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Message(Chat chat, String text) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Chat(long id) {
    }
}
