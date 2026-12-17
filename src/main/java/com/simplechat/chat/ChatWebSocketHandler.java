package com.simplechat.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(ChatWebSocketHandler.class);

    private final ChatService chatService;
    private final ObjectMapper objectMapper;

    public ChatWebSocketHandler(ChatService chatService, ObjectMapper objectMapper) {
        this.chatService = chatService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        chatService.addSession(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            IncomingMessage incoming = objectMapper.readValue(message.getPayload(), IncomingMessage.class);
            chatService.sendMessage(incoming.getNickname(), incoming.getText());
        } catch (IllegalArgumentException exception) {
            session.sendMessage(new TextMessage(chatService.serializeError(exception.getMessage())));
        } catch (IOException exception) {
            logger.warn("Received invalid chat message from session {}", session.getId(), exception);
            session.sendMessage(new TextMessage(chatService.serializeError("Invalid message format.")));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        chatService.removeSession(session);
    }
}
