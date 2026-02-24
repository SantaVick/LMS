package com.Discussion.dto;

import lombok.Data;

@Data
public class ChatMessage {
    private Long forumId;
    private String sender;
    private String content;
    private MessageType type;

    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE
    }
}