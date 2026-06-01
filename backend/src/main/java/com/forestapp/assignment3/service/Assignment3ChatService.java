package com.forestapp.assignment3.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.forestapp.assignment3.dto.ChatMessageResponse;
import com.forestapp.assignment3.dto.ChatPostRequest;
import com.forestapp.assignment3.dto.ChatPresenceResponse;
import com.forestapp.security.AppUserPrincipal;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class Assignment3ChatService {

    private static final String MESSAGE_KEY = "final:chat:messages";
    private static final String PRESENCE_KEY = "final:chat:presence";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final CopyOnWriteArrayList<ChatMessageResponse> fallbackMessages = new CopyOnWriteArrayList<ChatMessageResponse>();
    private final ConcurrentHashMap<Long, PresenceEntry> fallbackPresence = new ConcurrentHashMap<Long, PresenceEntry>();

    @Value("${app.final.chat.history-limit:80}")
    private int historyLimit;

    @Value("${app.final.chat.presence-window-seconds:300}")
    private long presenceWindowSeconds;

    public Assignment3ChatService(StringRedisTemplate redisTemplate,
                                  ObjectMapper objectMapper,
                                  SimpMessagingTemplate messagingTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.messagingTemplate = messagingTemplate;
    }

    public List<ChatMessageResponse> getRecentMessages(int requestedLimit, AppUserPrincipal principal) {
        touchPresence(principal);
        int limit = Math.max(1, Math.min(requestedLimit, historyLimit));
        try {
            List<String> rawMessages = redisTemplate.opsForList().range(MESSAGE_KEY, 0, limit - 1);
            if (rawMessages == null) {
                return Collections.emptyList();
            }
            List<ChatMessageResponse> messages = new ArrayList<ChatMessageResponse>();
            for (String rawMessage : rawMessages) {
                messages.add(withStorageMode(readMessage(rawMessage), "REDIS"));
            }
            Collections.reverse(messages);
            return messages;
        } catch (RuntimeException ex) {
            return fallbackMessages.stream()
                    .sorted(Comparator.comparing(ChatMessageResponse::getCreatedAt))
                    .skip(Math.max(0, fallbackMessages.size() - limit))
                    .map(message -> withStorageMode(message, "IN_MEMORY_FALLBACK"))
                    .collect(Collectors.toList());
        }
    }

    public ChatPresenceResponse getPresence(AppUserPrincipal principal) {
        touchPresence(principal);
        try {
            Map<Object, Object> rawEntries = redisTemplate.opsForHash().entries(PRESENCE_KEY);
            List<String> activeUsers = extractActiveUserNames(rawEntries);
            return ChatPresenceResponse.builder()
                    .activeCount(activeUsers.size())
                    .activeUsers(activeUsers)
                    .storageMode("REDIS")
                    .build();
        } catch (RuntimeException ex) {
            List<String> activeUsers = fallbackPresence.values().stream()
                    .filter(this::isPresenceFresh)
                    .sorted(Comparator.comparing(PresenceEntry::getUserName))
                    .map(PresenceEntry::getUserName)
                    .collect(Collectors.toList());
            return ChatPresenceResponse.builder()
                    .activeCount(activeUsers.size())
                    .activeUsers(activeUsers)
                    .storageMode("IN_MEMORY_FALLBACK")
                    .build();
        }
    }

    public ChatMessageResponse postMessage(ChatPostRequest request, AppUserPrincipal principal) {
        touchPresence(principal);
        ChatMessageResponse message = ChatMessageResponse.builder()
                .id(UUID.randomUUID().toString())
                .senderId(principal.getId())
                .senderName(principal.getFullName())
                .content(request.getContent().trim())
                .createdAt(LocalDateTime.now())
                .storageMode("REDIS")
                .build();

        ChatMessageResponse storedMessage = persistMessage(message);
        messagingTemplate.convertAndSend("/topic/chat", storedMessage);
        return storedMessage;
    }

    private ChatMessageResponse persistMessage(ChatMessageResponse message) {
        try {
            String raw = objectMapper.writeValueAsString(message);
            redisTemplate.opsForList().leftPush(MESSAGE_KEY, raw);
            redisTemplate.opsForList().trim(MESSAGE_KEY, 0, historyLimit - 1);
            return withStorageMode(message, "REDIS");
        } catch (IOException ex) {
            throw new IllegalStateException("Chat message serialization failed.", ex);
        } catch (RuntimeException ex) {
            fallbackMessages.add(message);
            while (fallbackMessages.size() > historyLimit) {
                fallbackMessages.remove(0);
            }
            return withStorageMode(message, "IN_MEMORY_FALLBACK");
        }
    }

    private void touchPresence(AppUserPrincipal principal) {
        PresenceEntry entry = new PresenceEntry(principal.getFullName(), epochSeconds(LocalDateTime.now()));
        try {
            redisTemplate.opsForHash().put(PRESENCE_KEY, String.valueOf(principal.getId()), writePresence(entry));
        } catch (RuntimeException ex) {
            fallbackPresence.put(principal.getId(), entry);
        }
    }

    private ChatMessageResponse readMessage(String rawMessage) {
        try {
            Map<String, Object> payload = objectMapper.readValue(
                    rawMessage,
                    new TypeReference<HashMap<String, Object>>() {});
            return ChatMessageResponse.builder()
                    .id(String.valueOf(payload.get("id")))
                    .senderId(Long.valueOf(String.valueOf(payload.get("senderId"))))
                    .senderName(String.valueOf(payload.get("senderName")))
                    .content(String.valueOf(payload.get("content")))
                    .createdAt(LocalDateTime.parse(String.valueOf(payload.get("createdAt"))))
                    .storageMode(String.valueOf(payload.get("storageMode")))
                    .build();
        } catch (IOException ex) {
            throw new IllegalStateException("Stored chat message could not be decoded.", ex);
        }
    }

    private String writePresence(PresenceEntry entry) {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("userName", entry.getUserName());
        payload.put("lastSeenEpochSeconds", entry.getLastSeenEpochSeconds());
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (IOException ex) {
            throw new IllegalStateException("Presence state could not be encoded.", ex);
        }
    }

    private PresenceEntry readPresence(Object rawPresence) {
        try {
            Map<String, Object> payload = objectMapper.readValue(
                    String.valueOf(rawPresence),
                    new TypeReference<HashMap<String, Object>>() {});
            return new PresenceEntry(
                    String.valueOf(payload.get("userName")),
                    Long.parseLong(String.valueOf(payload.get("lastSeenEpochSeconds"))));
        } catch (IOException ex) {
            throw new IllegalStateException("Presence state could not be decoded.", ex);
        }
    }

    private List<String> extractActiveUserNames(Map<Object, Object> rawEntries) {
        return rawEntries.values().stream()
                .map(this::readPresence)
                .filter(this::isPresenceFresh)
                .sorted(Comparator.comparing(PresenceEntry::getUserName))
                .map(PresenceEntry::getUserName)
                .collect(Collectors.toList());
    }

    private boolean isPresenceFresh(PresenceEntry entry) {
        long now = epochSeconds(LocalDateTime.now());
        return now - entry.getLastSeenEpochSeconds() <= presenceWindowSeconds;
    }

    private long epochSeconds(LocalDateTime value) {
        return value.toEpochSecond(ZoneOffset.UTC);
    }

    private ChatMessageResponse withStorageMode(ChatMessageResponse message, String storageMode) {
        return ChatMessageResponse.builder()
                .id(message.getId())
                .senderId(message.getSenderId())
                .senderName(message.getSenderName())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .storageMode(storageMode)
                .build();
    }

    private static final class PresenceEntry {
        private final String userName;
        private final long lastSeenEpochSeconds;

        private PresenceEntry(String userName, long lastSeenEpochSeconds) {
            this.userName = userName;
            this.lastSeenEpochSeconds = lastSeenEpochSeconds;
        }

        private String getUserName() {
            return userName;
        }

        private long getLastSeenEpochSeconds() {
            return lastSeenEpochSeconds;
        }
    }
}
