package com.Discussion.repository;

import com.Discussion.Model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByThreadIdAndParentCommentIsNullOrderByCreatedAtAsc(Long threadId);
    List<Comment> findByParentCommentIdOrderByCreatedAtAsc(Long parentCommentId);
    List<Comment> findByAuthorId(Long authorId);
    Integer countByThreadId(Long threadId);
}
