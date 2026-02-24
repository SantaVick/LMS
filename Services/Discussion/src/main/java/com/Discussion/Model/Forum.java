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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "forums")
@Cacheable
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class Forum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String title;

    private String description;


    @ElementCollection
    @Builder.Default
    private Set<String> categories = new HashSet<>();

    @ElementCollection
    @Builder.Default
    private Set<String> tags = new HashSet<>();

    @OneToMany(mappedBy = "forum", cascade = CascadeType.ALL)
    @Builder.Default
    @JsonIgnore
    private List<ForumThread> threads = new ArrayList<>();

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

}
