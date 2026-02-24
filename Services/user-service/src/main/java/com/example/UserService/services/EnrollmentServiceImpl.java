package com.example.UserService.services;


import com.example.UserService.Exceptions.DuplicateEnrollmentException;
import com.example.UserService.Exceptions.UserNotFoundException;
import com.example.UserService.model.User;
import com.example.UserService.model.UserEnrollment;
import com.example.UserService.repository.UserEnrollmentRepository;
import com.example.UserService.repository.UserRepository;
import com.example.UserService.response.EnrollmentRequest;
import com.example.UserService.response.EnrollmentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    private final UserEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    @Override
    public EnrollmentResponse enrollUser(
            String userId,
            EnrollmentRequest request,
            String enrolledBy
    ) {
        UUID userUUID = UUID.fromString(userId);
        UUID courseUUID = UUID.fromString(request.getCourseId());

        User user = userRepository.findById(userUUID)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found: " + userUUID));

        if (enrollmentRepository
                .findByUserIdAndCourseId(userUUID, courseUUID)
                .isPresent()) {
            throw new DuplicateEnrollmentException("Already enrolled");
        }

        UserEnrollment enrollment = UserEnrollment.builder()
                .user(user)
                .courseId(courseUUID)
                .courseName(request.getCourseName())
                .status(UserEnrollment.EnrollmentStatus.ACTIVE)
                .enrolledAt(LocalDateTime.now())
                .lastAccessedAt(LocalDateTime.now())
                .progressPercentage(0)
                .certificateEligible(request.isCertificateEligible())
                .build();

        return EnrollmentResponse.fromEntity(
                enrollmentRepository.save(enrollment)
        );
    }

    @Override
    public Page<EnrollmentResponse> getUserEnrollments(
            String userId,
            Pageable pageable
    ) {
        UUID userUUID = UUID.fromString(userId);

        return enrollmentRepository
                .findByUserId(userUUID, pageable)
                .map(EnrollmentResponse::fromEntity);
    }

    @Override
    public EnrollmentResponse updateProgress(
            String userId,
            String courseId,
            Integer progressPercentage
    ) {
        UUID userUUID = UUID.fromString(userId);
        UUID courseUUID = UUID.fromString(courseId);

        UserEnrollment enrollment = enrollmentRepository
                .findByUserIdAndCourseId(userUUID, courseUUID)
                .orElseThrow(() ->
                        new IllegalArgumentException("Not enrolled"));

        enrollment.setProgressPercentage(progressPercentage);
        enrollment.setLastAccessedAt(LocalDateTime.now());

        if (progressPercentage >= 100) {
            enrollment.setStatus(UserEnrollment.EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());
        }

        return EnrollmentResponse.fromEntity(
                enrollmentRepository.save(enrollment)
        );
    }

    @Override
    public EnrollmentResponse completeCourse(
            String userId,
            String courseId
    ) {
        UUID userUUID = UUID.fromString(userId);
        UUID courseUUID = UUID.fromString(courseId);

        UserEnrollment enrollment = enrollmentRepository
                .findByUserIdAndCourseId(userUUID, courseUUID)
                .orElseThrow(() ->
                        new IllegalArgumentException("Not enrolled"));

        enrollment.setStatus(UserEnrollment.EnrollmentStatus.COMPLETED);
        enrollment.setProgressPercentage(100);
        enrollment.setCompletedAt(LocalDateTime.now());

        return EnrollmentResponse.fromEntity(
                enrollmentRepository.save(enrollment)
        );
    }

    @Override
    public void unenrollUser(
            String userId,
            String courseId,
            String unenrolledBy
    ) {
        UUID userUUID = UUID.fromString(userId);
        UUID courseUUID = UUID.fromString(courseId);

        UserEnrollment enrollment = enrollmentRepository
                .findByUserIdAndCourseId(userUUID, courseUUID)
                .orElseThrow(() ->
                        new IllegalArgumentException("Not enrolled"));

        enrollment.setStatus(UserEnrollment.EnrollmentStatus.DROPPED);
        enrollmentRepository.save(enrollment);
    }

    @Override
    public List<EnrollmentResponse> getActiveEnrollments(String userId) {
        UUID userUUID = UUID.fromString(userId);

        return enrollmentRepository
                .findByUserIdAndStatus(
                        userUUID,
                        UserEnrollment.EnrollmentStatus.ACTIVE
                )
                .stream()
                .map(EnrollmentResponse::fromEntity)
                .toList();
    }

    @Override
    public Integer getOverallProgress(String userId) {
        UUID userUUID = UUID.fromString(userId);

        List<UserEnrollment> enrollments =
                enrollmentRepository.findByUserId(userUUID);

        if (enrollments.isEmpty()) return 0;

        return (int) Math.round(
                enrollments.stream()
                        .mapToInt(UserEnrollment::getProgressPercentage)
                        .average()
                        .orElse(0)
        );
    }
}
