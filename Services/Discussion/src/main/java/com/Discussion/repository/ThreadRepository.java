package com.Discussion.repository;

import com.Discussion.Model.ForumThread;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ThreadRepository extends JpaRepository<ForumThread, Long> {
    @Cacheable("threads")
    Optional<ForumThread> findById(Long id);

    List<ForumThread> findByForumIdAndPinnedTrue(Long forumId);
    List<ForumThread> findByForumIdOrderByCreatedAtDesc(Long forumId);
    List<ForumThread> findByAuthorId(Long authorId);

    @Query("SELECT t FROM ForumThread t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(t.content) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<ForumThread> searchByTitleOrContent(@Param("query") String query);
}
