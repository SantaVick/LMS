package com.CourseService.CourseService.repository;

import com.CourseService.CourseService.model.ProgressTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressTrackingRepository extends JpaRepository<ProgressTracking, Long> {

    Optional<ProgressTracking> findByStudentIdAndContentId(String studentId, Long contentId);
    List<ProgressTracking> findByStudentIdAndCourseId(String studentId, Long courseId);

    @Query("SELECT AVG(pt.progressPercentage) FROM ProgressTracking pt WHERE pt.studentId = :studentId AND pt.course.id = :courseId")
    Double findAverageProgressByStudentAndCourse(@Param("studentId") String studentId, @Param("courseId") Long courseId);

    @Query("SELECT COUNT(pt) FROM ProgressTracking pt WHERE pt.studentId = :studentId AND pt.course.id = :courseId AND pt.isCompleted = true")
    Long countCompletedContents(@Param("studentId") String studentId, @Param("courseId") Long courseId);
}
