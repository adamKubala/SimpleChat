package com.simplechat.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChatServiceTest {

    private final ChatService chatService = new ChatService(new ObjectMapper().findAndRegisterModules());

    @Test
    void keepsOnlyTheMostRecentFiftyMessages() {
        IntStream.rangeClosed(1, 51)
                .forEach(index -> chatService.sendMessage("Guest", "message " + index));

        List<ChatMessage> messages = chatService.getMessages();

        assertEquals(50, messages.size());
        assertEquals("message 2", messages.get(0).getText());
        assertEquals("message 51", messages.get(49).getText());
        assertEquals("Guest", messages.get(49).getNickname());
    }

    @Test
    void rejectsBlankAndOverlongMessages() {
        assertThrows(IllegalArgumentException.class, () -> chatService.sendMessage("Guest", "  "));
        assertThrows(IllegalArgumentException.class,
                () -> chatService.sendMessage("Guest", "x".repeat(ChatService.MAX_MESSAGE_LENGTH + 1)));
        assertThrows(IllegalArgumentException.class, () -> chatService.sendMessage("  ", "message"));
        assertThrows(IllegalArgumentException.class,
                () -> chatService.sendMessage("x".repeat(ChatService.MAX_NICKNAME_LENGTH + 1), "message"));
        assertEquals(0, chatService.getMessages().size());
    }
}
