package com.Discussion.dto;

import lombok.Builder;
import lombok.Data;

    @Data
    @Builder
    public class ForumWebSocketMessage {
        private String type;
        private Object payload;
        private Long forumId;
        private Long threadId;
    }

