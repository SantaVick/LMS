package com.CourseService.CourseService.service;

import com.CourseService.CourseService.DTO.CourseRequestDTO;
import com.CourseService.CourseService.DTO.CourseResponseDTO;

import java.util.List;

public interface CourseService {
    CourseResponseDTO createCourse(CourseRequestDTO courseRequest);
    CourseResponseDTO updateCourse(Long courseId, CourseRequestDTO courseRequest);
    void deleteCourse(Long courseId);
    CourseResponseDTO getCourseById(Long courseId);
    List<CourseResponseDTO> getAllCourses();
    List<CourseResponseDTO> getCoursesByInstructor(String instructorId); // Added this
    List<CourseResponseDTO> searchCourses(String keyword); // Added this
    CourseResponseDTO publishCourse(Long courseId); // Added this
    CourseResponseDTO archiveCourse(Long courseId); // Added this
}