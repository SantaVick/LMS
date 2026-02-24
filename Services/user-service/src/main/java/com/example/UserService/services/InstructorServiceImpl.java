package com.example.UserService.services;

import com.example.UserService.Exceptions.UnauthorizedAccessException;
import com.example.UserService.dto.UserResponse;
import com.example.UserService.model.User;
import com.example.UserService.model.UserEnrollment;
import com.example.UserService.repository.UserEnrollmentRepository;
import com.example.UserService.repository.UserRepository;
import com.example.UserService.response.EnrollmentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InstructorServiceImpl implements InstructorService {

    private final UserRepository userRepository;
    private final UserEnrollmentRepository enrollmentRepository;

    @Override
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public Page<UserResponse> getStudentsForCourse(
            String instructorId,
            String courseId,
            Pageable pageable
    ) {
        UUID courseUUID = UUID.fromString(courseId);

        List<UserEnrollment> enrollments =
                enrollmentRepository.findByCourseId(courseUUID);

        List<User> students = enrollments.stream()
                .map(UserEnrollment::getUser)
                .filter(u -> u.getUserType() == User.UserType.STUDENT)
                .toList();

        return new PageImpl<>(students, pageable, students.size())
                .map(UserResponse::fromEntity);
    }

    @Override
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public List<EnrollmentResponse> getCourseEnrollments(
            String instructorId,
            String courseId
    ) {
        UUID courseUUID = UUID.fromString(courseId);

        return enrollmentRepository.findByCourseId(courseUUID)
                .stream()
                .map(EnrollmentResponse::fromEntity)
                .toList();
    }

    @Override
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public void updateStudentGrade(
            String instructorId,
            String studentId,
            String courseId,
            Double grade
    ) {
        UUID studentUUID = UUID.fromString(studentId);
        UUID courseUUID = UUID.fromString(courseId);

        UserEnrollment enrollment = enrollmentRepository
                .findByUserIdAndCourseId(studentUUID, courseUUID)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not enrolled in course"));

        enrollment.setGrade(grade);
        enrollmentRepository.save(enrollment);
    }

    @Override
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public void sendMessageToStudents(
            String instructorId,
            String courseId,
            String message
    ) {
        UUID courseUUID = UUID.fromString(courseId);

        enrollmentRepository.findByCourseId(courseUUID)
                .forEach(e ->
                        log.debug("Send message to {}: {}",
                                e.getUser().getEmail(), message)
                );
    }

    @Override
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public Page<String> getAssignedCourses(String instructorId, Pageable pageable) {
        return Page.empty(pageable);
    }
}