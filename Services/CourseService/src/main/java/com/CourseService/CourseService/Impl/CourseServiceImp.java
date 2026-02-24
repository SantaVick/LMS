package com.CourseService.CourseService.Impl;

import com.CourseService.CourseService.DTO.CourseRequestDTO;
import com.CourseService.CourseService.DTO.CourseResponseDTO;
import com.CourseService.CourseService.Exceptions.ResourceNotFoundException;
import com.CourseService.CourseService.enums.CourseLevel;
import com.CourseService.CourseService.enums.CourseStatus;
import com.CourseService.CourseService.model.Course;
import com.CourseService.CourseService.repository.CourseRepository;
import com.CourseService.CourseService.service.CourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
public class CourseServiceImp implements CourseService {

    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public CourseResponseDTO createCourse(CourseRequestDTO courseRequestDTO) {
        log.info("Creating new course with title: {}", courseRequestDTO.getTitle());

        Course course = Course.builder()
                .title(courseRequestDTO.getTitle())
                .description(courseRequestDTO.getDescription())
                .instructorId(courseRequestDTO.getInstructorId())
                .level(CourseLevel.valueOf(courseRequestDTO.getLevel().toUpperCase()))
                .price(courseRequestDTO.getPrice()) // Removed Double.valueOf() - price should already be Double
                .category(courseRequestDTO.getCategory())
                .thumbnailUrl(courseRequestDTO.getThumbnailUrl())
                .build();

        Course savedCourse = courseRepository.save(course);
        log.info("Course Created Successfully with ID {}", savedCourse.getId());
        return mapToCourseResponseDTO(savedCourse);
    }

    @Override
    @Transactional
    public CourseResponseDTO updateCourse(Long courseId, CourseRequestDTO courseRequestDTO) {
        log.info("Updating course with ID {}", courseId);

        Course course = getCourseEntity(courseId);

        course.setTitle(courseRequestDTO.getTitle());
        course.setDescription(courseRequestDTO.getDescription());
        course.setLevel(CourseLevel.valueOf(courseRequestDTO.getLevel().toUpperCase()));
        course.setPrice(courseRequestDTO.getPrice()); // Removed Double.valueOf()
        course.setCategory(courseRequestDTO.getCategory());
        course.setThumbnailUrl(courseRequestDTO.getThumbnailUrl());

        Course updatedCourse = courseRepository.save(course);
        log.info("Course updated successfully with ID {}", courseId);
        return mapToCourseResponseDTO(updatedCourse);
    }

    @Override
    @Transactional
    public void deleteCourse(Long courseId) {
        log.info("Deleting Course with ID {}", courseId);

        Course course = getCourseEntity(courseId);
        courseRepository.delete(course);

        log.info("Course deleted successfully: {}", courseId);
    }

    @Override
    public CourseResponseDTO getCourseById(Long courseId) {
        log.info("Fetching course with id: {}", courseId);

        Course course = getCourseEntity(courseId);
        return mapToCourseResponseDTO(course);
    }

    @Override
    public List<CourseResponseDTO> getAllCourses() {
        log.info("Fetching all courses");

        return courseRepository.findAll().stream()
                .map(this::mapToCourseResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseResponseDTO> getCoursesByInstructor(String instructorId) {
        log.info("Fetching courses for instructor: {}", instructorId);

        return courseRepository.findByInstructorId(instructorId).stream()
                .map(this::mapToCourseResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseResponseDTO> searchCourses(String keyword) {
        log.info("Searching courses with keyword: {}", keyword);

        return courseRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword).stream()
                .map(this::mapToCourseResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CourseResponseDTO publishCourse(Long courseId) {
        log.info("Publishing course with ID: {}", courseId);

        Course course = getCourseEntity(courseId);
        course.setStatus(CourseStatus.PUBLISHED);

        Course publishedCourse = courseRepository.save(course);
        log.info("Course published successfully with ID: {}", courseId);

        return mapToCourseResponseDTO(publishedCourse);
    }

    @Override
    @Transactional
    public CourseResponseDTO archiveCourse(Long courseId) {
        log.info("Archiving course with ID: {}", courseId);

        Course course = getCourseEntity(courseId);
        course.setStatus(CourseStatus.ARCHIVED);

        Course archivedCourse = courseRepository.save(course);
        log.info("Course archived successfully with ID: {}", courseId);

        return mapToCourseResponseDTO(archivedCourse);
    }

    // This should NOT be in the interface - it's a private helper method
    private Course getCourseEntity(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
    }

    private CourseResponseDTO mapToCourseResponseDTO(Course course) {
        CourseResponseDTO response = new CourseResponseDTO();

        // Fixed: setting course values, not response values
        response.setId(course.getId()); // Fixed: was response.getId()
        response.setTitle(course.getTitle()); // Fixed: was response.getTitle()
        response.setDescription(course.getDescription());
        response.setInstructorId(course.getInstructorId());
        response.setStatus(course.getStatus().name());
        response.setLevel(course.getLevel().name());
        response.setPrice(course.getPrice());
        response.setCategory(course.getCategory());
        response.setThumbnailUrl(course.getThumbnailUrl());
        response.setAverageRating(course.getAverageRating());
        response.setTotalStudents(course.getTotalStudents());
        response.setCreatedAt(course.getCreatedAt());
        response.setUpdatedAt(course.getUpdatedAt());

        return response;
    }
}