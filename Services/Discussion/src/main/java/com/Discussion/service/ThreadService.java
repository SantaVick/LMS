package com.Discussion.service;

import com.Discussion.Model.Forum;
import com.Discussion.Model.ForumThread;
import com.Discussion.repository.ForumRepository;
import com.Discussion.repository.ThreadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class ThreadService {

    private final ThreadRepository threadRepository;
    private final ForumRepository forumRepository;
    private final UserReputationService reputationService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @CacheEvict(value = {"threads", "forums"}, allEntries = true)
    public ForumThread createThread(Long forumId, ForumThread thread) {
        Forum forum = forumRepository.findById(forumId)
                .orElseThrow(() -> new RuntimeException("Forum not found"));

        thread.setForum(forum);
        ForumThread savedThread = threadRepository.save(thread);

        // Award reputation points
        reputationService.awardPoints(thread.getAuthorId(), 10, "THREAD_CREATED");

        // Send Kafka event
        kafkaTemplate.send("thread-events", "THREAD_CREATED", savedThread);

        return savedThread;
    }

    @Cacheable("threads")
    public Optional<ForumThread> getThread(Long id) {
        return threadRepository.findById(id);
    }

    public List<ForumThread> getThreadsByForum(Long forumId) {
        return threadRepository.findByForumIdOrderByCreatedAtDesc(forumId);
    }

    public List<ForumThread> getPinnedThreads(Long forumId) {
        return threadRepository.findByForumIdAndPinnedTrue(forumId);
    }

    @CacheEvict(value = "threads", allEntries = true)
    public ForumThread likeThread(Long threadId, Long userId) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new RuntimeException("Thread not found"));

        if (thread.getLikedByUsers().contains(userId)) {
            thread.removeLike(userId);
        } else {
            thread.addLike(userId);
            reputationService.awardPoints(thread.getAuthorId(), 2, "THREAD_LIKED");
        }

        ForumThread updatedThread = threadRepository.save(thread);
        kafkaTemplate.send("thread-events", "THREAD_LIKED", updatedThread);

        return updatedThread;
    }

    @CacheEvict(value = "threads", allEntries = true)
    public ForumThread pinThread(Long threadId, Boolean pinned) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new RuntimeException("Thread not found"));

        thread.setPinned(pinned);
        return threadRepository.save(thread);
    }

    @CacheEvict(value = "threads", allEntries = true)
    public ForumThread lockThread(Long threadId, Boolean locked) {
        ForumThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new RuntimeException("Thread not found"));

        thread.setLocked(locked);
        return threadRepository.save(thread);
    }

    public List<ForumThread> searchThreads(String query) {
        return threadRepository.searchByTitleOrContent(query);
    }
}
