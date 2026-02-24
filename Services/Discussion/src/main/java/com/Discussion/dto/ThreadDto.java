package com.Discussion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ThreadDto {
    private Long id;
    private String title;
    private String content;
    private Long forumId;
    private Long authorId;
    private String authorName;
    private Boolean pinned;
    private Boolean locked;
    private Integer likeCount;
    private Integer commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
