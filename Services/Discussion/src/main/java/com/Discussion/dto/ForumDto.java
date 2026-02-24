package com.Discussion.dto;

import java.util.Set;


public class ForumDto {
    private Long id;
    private String title;
    private String description;
    private Set<String> categories;
    private Set<String> tags;
    private int threadCount;
    private boolean active;
}
