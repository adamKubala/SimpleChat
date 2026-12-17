package com.simplechat.chat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class ChatService {

    public static final int MAX_MESSAGES = 50;
    public static final int MAX_MESSAGE_LENGTH = 1000;
    public static final int MAX_NICKNAME_LENGTH = 24;

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    private final Deque<ChatMessage> messages = new ArrayDeque<>();
    private final Set<WebSocketSession> sessions = new HashSet<>();
    private final ObjectMapper objectMapper;

    public ChatService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public synchronized void addSession(WebSocketSession session) throws IOException {
        sessions.add(session);
        for (ChatMessage message : messages) {
            session.sendMessage(new TextMessage(serialize(message)));
        }
    }

    public synchronized void removeSession(WebSocketSession session) {
        sessions.remove(session);
    }

    public synchronized void sendMessage(String nickname, String text) {
        String normalizedNickname = nickname == null ? "" : nickname.trim();
        if (normalizedNickname.isEmpty()) {
            throw new IllegalArgumentException("Nickname cannot be empty.");
        }
        if (normalizedNickname.length() > MAX_NICKNAME_LENGTH) {
            throw new IllegalArgumentException("Nickname cannot exceed 24 characters.");
        }

        String normalizedText = text == null ? "" : text.trim();
        if (normalizedText.isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty.");
        }
        if (normalizedText.length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException("Message cannot exceed 1,000 characters.");
        }

        ChatMessage message = new ChatMessage(
                UUID.randomUUID().toString(),
                normalizedNickname,
                normalizedText,
                Instant.now());
        if (messages.size() == MAX_MESSAGES) {
            messages.removeFirst();
        }
        messages.addLast(message);

        TextMessage payload = new TextMessage(serialize(message));
        Set<WebSocketSession> failedSessions = new HashSet<>();
        for (WebSocketSession session : sessions) {
            if (!session.isOpen()) {
                failedSessions.add(session);
                continue;
            }
            try {
                session.sendMessage(payload);
            } catch (IOException exception) {
                logger.warn("Could not deliver chat message to session {}", session.getId(), exception);
                failedSessions.add(session);
            }
        }
        sessions.removeAll(failedSessions);
    }

    public synchronized List<ChatMessage> getMessages() {
        return new ArrayList<>(messages);
    }

    public String serializeError(String error) {
        try {
            return objectMapper.writeValueAsString(Map.of("type", "error", "message", error));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize chat error.", exception);
        }
    }

    private String serialize(ChatMessage message) {
        try {
            return objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize chat message.", exception);
        }
    }
}
