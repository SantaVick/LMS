package com.Discussion.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "forums")
@Cacheable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class ForumThread {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String title;

    @NotBlank
    @Column(columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forum_id")
    @JsonIgnore
    private Forum forum;

    private Long authorId;
    private String authorName;

    @Builder.Default
    private Boolean pinned = false;

    @Builder.Default
    private Boolean locked = false;

    @Builder.Default
    private Integer likeCount = 0;

    @ElementCollection
    @Builder.Default
    private Set<Long> likedByUsers = new HashSet<>();

    @OneToMany(mappedBy = "thread", cascade = CascadeType.ALL)
    @Builder.Default
    @OrderBy("createdAt ASC")
    @JsonIgnore
    private List<Comment> comments = new ArrayList<>();

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public void addLike(Long userId) {
        if (!likedByUsers.contains(userId)) {
            likedByUsers.add(userId);
            likeCount++;
        }
    }

    public void removeLike(Long userId) {
        if (likedByUsers.contains(userId)) {
            likedByUsers.remove(userId);
            likeCount--;
        }
    }
}
