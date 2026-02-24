package com.CourseService.CourseService.controller;

import com.CourseService.CourseService.DTO.CourseRequestDTO;
import com.CourseService.CourseService.DTO.CourseResponseDTO;
import com.CourseService.CourseService.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<CourseResponseDTO> createCourse(@Valid @RequestBody CourseRequestDTO courseRequest){
        CourseResponseDTO createdCourse = courseService.createCourse(courseRequest);
        return new ResponseEntity<>(createdCourse, HttpStatus.CREATED);
    }

    @PutMapping("/{courseId}")
    public ResponseEntity<CourseResponseDTO> updateCourse(@PathVariable Long courseId, @Valid @RequestBody CourseRequestDTO courseRequestDTO){
        CourseResponseDTO updatedCourse = courseService.updateCourse(courseId, courseRequestDTO);
        return ResponseEntity.ok(updatedCourse);

    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long courseId){
        courseService.deleteCourse(courseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<CourseResponseDTO>> getAllCourses(){
        List<CourseResponseDTO> courses = courseService.getAllCourses();
        return ResponseEntity.ok(courses);
    }
    @GetMapping("/instructor/{instructorId}")
    public ResponseEntity<List<CourseResponseDTO>> getCoursesByInstructor(@PathVariable String instructorId){
        List<CourseResponseDTO> instructor = courseService.getCoursesByInstructor(instructorId);
        return ResponseEntity.ok(instructor);
    }

    @GetMapping("/{courseId}")
    public ResponseEntity<CourseResponseDTO> getCourse(@PathVariable Long courseId){
        CourseResponseDTO responseDTO = courseService.getCourseById(courseId);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CourseResponseDTO>> searchCourses(@RequestParam String keyword) {
        List<CourseResponseDTO> courses = courseService.searchCourses(keyword);
        return ResponseEntity.ok(courses);
    }

    @PostMapping("/{courseId}/publish")
    public ResponseEntity<CourseResponseDTO> publishCourse(@PathVariable Long courseId) {
        CourseResponseDTO publishedCourse = courseService.publishCourse(courseId);
        return ResponseEntity.ok(publishedCourse);
    }

    @PostMapping("/{courseId}/archive")
    public ResponseEntity<CourseResponseDTO> archiveCourse(@PathVariable Long courseId) {
        CourseResponseDTO archivedCourse = courseService.archiveCourse(courseId);
        return ResponseEntity.ok(archivedCourse);
    }
}

