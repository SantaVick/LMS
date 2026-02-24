package com.example.UserService.repository;

import com.example.UserService.model.UserEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserEnrollmentRepository extends JpaRepository<UserEnrollment, UUID> {

    List<UserEnrollment> findByUserId(UUID userId);

    Page<UserEnrollment> findByUserId(UUID userId, Pageable pageable);

    Optional<UserEnrollment> findByUserIdAndCourseId(UUID userId, UUID courseId);

    List<UserEnrollment> findByCourseId(UUID courseId);

    List<UserEnrollment> findByUserIdAndStatus(
            UUID userId,
            UserEnrollment.EnrollmentStatus status
    );

    @Query("""
        SELECT COUNT(e)
        FROM UserEnrollment e
        WHERE e.user.id = :userId
          AND e.status = 'COMPLETED'
    """)
    Long countCompletedCourses(@Param("userId") UUID userId);

    @Query("""
        SELECT e
        FROM UserEnrollment e
        WHERE e.courseId = :courseId
          AND e.status = 'ACTIVE'
    """)
    List<UserEnrollment> findActiveEnrollmentsByCourse(
            @Param("courseId") UUID courseId
    );

    @Query("""
        SELECT e.courseId, COUNT(e)
        FROM UserEnrollment e
        WHERE e.user.userType = 'STUDENT'
          AND e.status = 'ACTIVE'
        GROUP BY e.courseId
    """)
    List<Object[]> countActiveStudentsPerCourse();

    @Query("""
        SELECT e
        FROM UserEnrollment e
        WHERE e.user.id = :userId
          AND (
              e.courseId = :courseId
              OR LOWER(e.courseName) LIKE LOWER(CONCAT('%', :courseName, '%'))
          )
    """)
    Page<UserEnrollment> searchEnrollments(
            @Param("userId") UUID userId,
            @Param("courseId") UUID courseId,
            @Param("courseName") String courseName,
            Pageable pageable
    );
}
