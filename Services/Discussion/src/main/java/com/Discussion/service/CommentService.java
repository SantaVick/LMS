package com.Discussion.service;

import com.Discussion.Model.Comment;
import com.Discussion.Model.ForumThread;
import com.Discussion.repository.CommentRepository;
import com.Discussion.repository.ThreadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
@Slf4j
public class CommentService {

    private final CommentRepository commentRepository;
    private final ThreadRepository threadRepository;
    private final UserReputationService reputationService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public Comment createComment(Long threadId, Comment comment, Long parentCommentId) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new RuntimeException("Thread not found"));

        if (thread.getLocked()) {
            throw new RuntimeException("Thread is locked");
        }

        comment.setThread(thread);

        if (parentCommentId != null) {
            Comment parentComment = commentRepository.findById(parentCommentId)
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));
            comment.setParentComment(parentComment);
        }

        Comment savedComment = commentRepository.save(comment);

        // Award reputation points
        reputationService.awardPoints(comment.getAuthorId(), 5, "COMMENT_CREATED");

        // Send Kafka event
        kafkaTemplate.send("comment-events", "COMMENT_CREATED", savedComment);

        return savedComment;
    }

    public List<Comment> getCommentsByThread(Long threadId) {
        return commentRepository.findByThreadIdAndParentCommentIsNullOrderByCreatedAtAsc(threadId);
    }

    public Comment likeComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (comment.getLikedByUsers().contains(userId)) {
            comment.removeLike(userId);
        } else {
            comment.addLike(userId);
            reputationService.awardPoints(comment.getAuthorId(), 1, "COMMENT_LIKED");
        }

        Comment updatedComment = commentRepository.save(comment);
        kafkaTemplate.send("comment-events", "COMMENT_LIKED", updatedComment);

        return updatedComment;
    }

    public Comment hideComment(Long commentId, Boolean hidden) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        comment.setHidden(hidden);
        return commentRepository.save(comment);
    }
}
