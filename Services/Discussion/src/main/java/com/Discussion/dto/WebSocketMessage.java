package com.Discussion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WebSocketMessage {
    private String type; // NEW_THREAD, NEW_COMMENT, LIKE, etc.
    private Object payload;
    private Long forumId;
    private Long threadId;
}
