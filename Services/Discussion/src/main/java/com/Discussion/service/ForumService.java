package com.Discussion.service;

import com.Discussion.Model.Forum;
import com.Discussion.repository.ForumRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ForumService {

    private final ForumRepository forumRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @CacheEvict(value = {"forums", "threads"}, allEntries = true)
    public Forum createForum(Forum forum) {
        Forum savedForum = forumRepository.save(forum);
        kafkaTemplate.send("forum-events", "FORUM_CREATED", savedForum);
        return savedForum;
    }

    @Cacheable("forums")
    public Optional<Forum> getForum(Long id) {
        return forumRepository.findById(id);
    }

    public List<Forum> getAllForums() {
        return forumRepository.findAll();
    }

    @CacheEvict(value = {"forums", "threads"}, allEntries = true)
    public Forum updateForum(Long id, Forum forumDetails) {
        return forumRepository.findById(id)
                .map(forum -> {
                    forum.setTitle(forumDetails.getTitle());
                    forum.setDescription(forumDetails.getDescription());
                    forum.setCategories(forumDetails.getCategories());
                    forum.setTags(forumDetails.getTags());
                    return forumRepository.save(forum);
                })
                .orElseThrow(() -> new RuntimeException("Forum not found"));
    }

    @CacheEvict(value = {"forums", "threads"}, allEntries = true)
    public void deleteForum(Long id) {
        forumRepository.deleteById(id);
        kafkaTemplate.send("forum-events", "FORUM_DELETED", id);
    }
}
