package com.Discussion.repository;

import com.Discussion.Model.Forum;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ForumRepository extends JpaRepository<Forum, Long> {
    @Cacheable("forums")
    Optional<Forum> findById(Long id);

    List<Forum> findByCategoriesContaining(String category);
    List<Forum> findByTagsContaining(String tag);
}
