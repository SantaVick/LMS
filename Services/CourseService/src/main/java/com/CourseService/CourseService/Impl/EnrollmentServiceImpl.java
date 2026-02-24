package com.CourseService.CourseService.Impl;

import com.CourseService.CourseService.DTO.EnrollmentDTO;
import com.CourseService.CourseService.Exceptions.ResourceNotFoundException;
import com.CourseService.CourseService.enums.EnrollmentStatus;
import com.CourseService.CourseService.model.Course;
import com.CourseService.CourseService.model.Enrollment;
import com.CourseService.CourseService.repository.CourseRepository;
import com.CourseService.CourseService.repository.EnrollmentRepository;
import com.CourseService.CourseService.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public EnrollmentDTO enrollStudent (Long courseId, EnrollmentDTO enrollmentDTO){
        log.info("Enrolling student {} in course ID {}", enrollmentDTO.getStudentId(), courseId);

        Course course = getCourseEntity(courseId);

        enrollmentRepository.findByCourseIdAndStudentId(courseId, enrollmentDTO.getStudentId())
                .ifPresent(enrollment -> {
                    throw new IllegalArgumentException("Student already enrolled in this course");
                });

        Enrollment enrollment = Enrollment.builder()
                .studentId(enrollmentDTO.getStudentId())
                .course(course)
                .build();

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        // Update course student count
        course.setTotalStudents(course.getTotalStudents() + 1);
        courseRepository.save(course);

        log.info("Student enrolled successfully in course ID: {}", courseId);

        return mapToEnrollmentDTO(savedEnrollment);
    }

    @Transactional
    public void unenrollStudent(Long courseId, String studentId) {
        log.info("Unenrolling student {} from course ID: {}", studentId, courseId);

        Enrollment enrollment = enrollmentRepository.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        enrollmentRepository.delete(enrollment);

        // Update course student count
        Course course = getCourseEntity(courseId);
        course.setTotalStudents(Math.max(0, course.getTotalStudents() - 1));
        courseRepository.save(course);

        log.info("Student unenrolled successfully from course ID: {}", courseId);
    }

    @Transactional
    public EnrollmentDTO completeEnrollment(Long courseId, String studentId) {
        log.info("Marking enrollment as completed for student {} in course ID: {}", studentId, courseId);

        Enrollment enrollment = enrollmentRepository.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        enrollment.setCompletedAt(java.time.LocalDateTime.now());

        Enrollment completedEnrollment = enrollmentRepository.save(enrollment);
        log.info("Enrollment marked as completed for student {} in course ID: {}", studentId, courseId);

        return mapToEnrollmentDTO(completedEnrollment);
    }

    public List<EnrollmentDTO> getStudentEnrollments(String studentId) {
        log.info("Fetching enrollments for student: {}", studentId);

        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(this::mapToEnrollmentDTO)
                .collect(Collectors.toList());
    }

    public List<EnrollmentDTO> getCourseEnrollments(Long courseId) {
        log.info("Fetching enrollments for course ID: {}", courseId);

        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(this::mapToEnrollmentDTO)
                .collect(Collectors.toList());
    }

    private Course getCourseEntity(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
    }

    private EnrollmentDTO mapToEnrollmentDTO(Enrollment enrollment) {
        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setStudentId(enrollment.getStudentId());
        return dto;
    }
}
