package com.Discussion.kafkaconfig;

import com.Discussion.Model.Comment;
import com.Discussion.Model.ForumThread;
import com.Discussion.dto.ForumWebSocketMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;



@RequiredArgsConstructor
@Component
@Slf4j
public class KafkaEventConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    // Thread events listener
    @KafkaListener(topics = "thread-events", groupId = "forum-group")
    public void consumeThreadEvents(ForumThread thread) {
        String eventType = "THREAD_UPDATED"; // You may get this from Kafka payload

        log.info("Received thread event: {} for thread: {}", eventType, thread.getId());

        ForumWebSocketMessage message = ForumWebSocketMessage.builder()
                .type(eventType)
                .payload(thread)
                .forumId(thread.getForum().getId())
                .threadId(thread.getId())
                .build();

        messagingTemplate.convertAndSend("/topic/forum/" + thread.getForum().getId(), message);
    }

    // Comment events listener
    @KafkaListener(topics = "comment-events", groupId = "forum-group")
    public void consumeCommentEvents(Comment comment) {
        String eventType = "COMMENT_CREATED"; // You may get this from Kafka payload

        log.info("Received comment event: {} for comment: {}", eventType, comment.getId());

        ForumWebSocketMessage message = ForumWebSocketMessage.builder()
                .type(eventType)
                .payload(comment)
                .threadId(comment.getThread().getId())
                .forumId(comment.getThread().getForum().getId())
                .build();

        messagingTemplate.convertAndSend(
                "/topic/forum/" + comment.getThread().getForum().getId(),
                message
        );
    }
}
