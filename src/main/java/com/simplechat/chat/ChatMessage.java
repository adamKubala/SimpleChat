package com.simplechat.chat;

import java.time.Instant;

public class ChatMessage {

    private String type;
    private String id;
    private String nickname;
    private String text;
    private Instant timestamp;

    public ChatMessage() {
    }

    public ChatMessage(String id, String nickname, String text, Instant timestamp) {
        this.type = "message";
        this.id = id;
        this.nickname = nickname;
        this.text = text;
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public String getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getText() {
        return text;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
