package com.CourseService.CourseService.repository;

import com.CourseService.CourseService.enums.EnrollmentStatus;
import com.CourseService.CourseService.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByCourseIdAndStudentId(Long courseId, String studentId);
    List<Enrollment> findByStudentId(String studentId);
    List<Enrollment> findByCourseId(Long courseId);
    Long countByCourseIdAndStatus(Long courseId, EnrollmentStatus status);
}
