package com.CourseService.CourseService.Impl;

import com.CourseService.CourseService.DTO.CourseContentDTO;
import com.CourseService.CourseService.Exceptions.ResourceNotFoundException;
import com.CourseService.CourseService.enums.ContentType;
import com.CourseService.CourseService.model.Course;
import com.CourseService.CourseService.model.CourseContent;
import com.CourseService.CourseService.repository.CourseContentRepository;
import com.CourseService.CourseService.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseContentServiceImpl {

    private final CourseContentRepository contentRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public CourseContentDTO addContentToCourse(Long courseId, CourseContentDTO contentDTO) {
        log.info("Adding content to course ID: {}", courseId);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        CourseContent content = CourseContent.builder()
                .title(contentDTO.getTitle())
                .description(contentDTO.getDescription())
                .type(ContentType.valueOf(contentDTO.getType().toUpperCase()))
                .contentUrl(contentDTO.getContentUrl())
                .duration(contentDTO.getDuration())
                .orderIndex(contentDTO.getOrderIndex())
                .course(course)
                .build();

        CourseContent savedContent = contentRepository.save(content);
        log.info("Content added successfully with ID: {}", savedContent.getId());

        return mapToContentDTO(savedContent);
    }

    @Transactional
    public CourseContentDTO updateContent(Long contentId, CourseContentDTO contentDTO) {
        log.info("Updating content with ID: {}", contentId);

        CourseContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + contentId));

        content.setTitle(contentDTO.getTitle());
        content.setDescription(contentDTO.getDescription());
        content.setType(ContentType.valueOf(contentDTO.getType().toUpperCase()));
        content.setContentUrl(contentDTO.getContentUrl());
        content.setDuration(contentDTO.getDuration());
        content.setOrderIndex(contentDTO.getOrderIndex());

        CourseContent updatedContent = contentRepository.save(content);
        log.info("Content updated successfully with ID: {}", contentId);

        return mapToContentDTO(updatedContent);
    }

    @Transactional
    public void deleteContent(Long contentId) {
        log.info("Deleting content with ID: {}", contentId);

        CourseContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + contentId));

        contentRepository.delete(content);
        log.info("Content deleted successfully with ID: {}", contentId);
    }

    public List<CourseContentDTO> getCourseContents(Long courseId) {
        log.info("Fetching contents for course ID: {}", courseId);

        return contentRepository.findByCourseIdOrderByOrderIndex(courseId).stream()
                .map(this::mapToContentDTO)
                .collect(Collectors.toList());
    }

    public CourseContentDTO getContentById(Long contentId) {
        log.info("Fetching content with ID: {}", contentId);

        CourseContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + contentId));

        return mapToContentDTO(content);
    }

    private CourseContentDTO mapToContentDTO(CourseContent content) {
        CourseContentDTO dto = new CourseContentDTO();
        dto.setId(content.getId());
        dto.setTitle(content.getTitle());
        dto.setDescription(content.getDescription());
        dto.setType(content.getType().name());
        dto.setContentUrl(content.getContentUrl());
        dto.setDuration(content.getDuration());
        dto.setOrderIndex(content.getOrderIndex());
        dto.setCourseId(content.getCourse().getId());
        return dto;
    }
}