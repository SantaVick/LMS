package com.CourseService.CourseService.controller;

import com.CourseService.CourseService.DTO.CourseContentDTO;
import com.CourseService.CourseService.Impl.CourseContentServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}/contents") // Fixed: added missing slash
@RequiredArgsConstructor
public class CourseContentController {

    private final CourseContentServiceImpl courseContentService;

    @PostMapping
    public ResponseEntity<CourseContentDTO> addContent(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseContentDTO courseContentDTO) {
        CourseContentDTO createdContent = courseContentService.addContentToCourse(courseId, courseContentDTO);
        return new ResponseEntity<>(createdContent, HttpStatus.CREATED);
    }

    @PutMapping("/{contentId}")
    public ResponseEntity<CourseContentDTO> updateContent(
            @PathVariable Long contentId,
            @Valid @RequestBody CourseContentDTO courseContentDTO) {
        CourseContentDTO updatedContent = courseContentService.updateContent(contentId, courseContentDTO);
        return ResponseEntity.ok(updatedContent);
    }

    @DeleteMapping("/{contentId}")
    public ResponseEntity<Void> deleteContent(@PathVariable Long contentId) {
        courseContentService.deleteContent(contentId); // Fixed: removed return value assignment
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<CourseContentDTO>> getAllContent(@PathVariable Long courseId) { // Fixed: parameter should be courseId
        List<CourseContentDTO> contents = courseContentService.getCourseContents(courseId); // Fixed: correct method name
        return ResponseEntity.ok(contents);
    }

    @GetMapping("/{contentId}")
    public ResponseEntity<CourseContentDTO> getContent(@PathVariable Long contentId) {
        CourseContentDTO content = courseContentService.getContentById(contentId); // Fixed: correct method name
        return ResponseEntity.ok(content);
    }
}