package com.CourseService.CourseService.repository;

import com.CourseService.CourseService.model.CourseContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseContentRepository extends JpaRepository<CourseContent, Long> {
    List<CourseContent> findByCourseIdOrderByOrderIndex(Long courseId); // Fixed method name

    @Query("SELECT COUNT(cc) FROM CourseContent cc WHERE cc.course.id = :courseId")
    Long countByCourseId(@Param("courseId") Long courseId);
}
