package com.example.UserService.services;

import com.example.UserService.Exceptions.UnauthorizedAccessException;
import com.example.UserService.Exceptions.UserNotFoundException;
import com.example.UserService.dto.UserResponse;
import com.example.UserService.model.User;
import com.example.UserService.repository.UserEnrollmentRepository;
import com.example.UserService.repository.UserActivityRepository;
import com.example.UserService.repository.UserRepository;
import com.example.UserService.response.AnalyticsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final UserEnrollmentRepository enrollmentRepository;
    private final UserActivityRepository activityRepository;

    @Override
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public AnalyticsResponse getAnalytics(LocalDate startDate, LocalDate endDate) {
        log.info("Generating analytics from {} to {}", startDate, endDate);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        // Total users
        Long totalUsers = userRepository.count();

        // Active users (logged in last 30 days)
        Long activeUsers = userRepository.countActiveUsersSince(LocalDateTime.now().minusDays(30));

        // New users today
        Long newUsersToday = userRepository.countUsersRegisteredBetween(
                LocalDate.now().atStartOfDay(),
                LocalDate.now().atTime(LocalTime.MAX));

        // Users by type
        List<Object[]> usersByTypeRaw = userRepository.countUsersByType();
        Map<String, Long> usersByType = usersByTypeRaw.stream()
                .collect(Collectors.toMap(
                        obj -> ((String) obj[0]),
                        obj -> ((Long) obj[1])
                ));

        // Enrollments by course
        List<Object[]> enrollmentsByCourseRaw = enrollmentRepository.countActiveStudentsPerCourse();
        Map<String, Long> enrollmentsByCourse = enrollmentsByCourseRaw.stream()
                .collect(Collectors.toMap(
                        obj -> ((String) obj[0]),
                        obj -> ((Long) obj[1])
                ));

        // Daily registrations (last 30 days)
        Map<LocalDate, Long> dailyRegistrations = new HashMap<>();
        for (int i = 0; i < 30; i++) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dateStart = date.atStartOfDay();
            LocalDateTime dateEnd = date.atTime(LocalTime.MAX);

            Long count = userRepository.countUsersRegisteredBetween(dateStart, dateEnd);
            dailyRegistrations.put(date, count);
        }

        // Growth percentage (last month vs previous month)
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime lastMonthStart = monthStart.minusMonths(1);
        LocalDateTime lastMonthEnd = monthStart.minusSeconds(1);

        Long thisMonthUsers = userRepository.countUsersRegisteredBetween(monthStart, LocalDateTime.now());
        Long lastMonthUsers = userRepository.countUsersRegisteredBetween(lastMonthStart, lastMonthEnd);

        double growthPercentage = lastMonthUsers == 0 ? 100.0 :
                ((double) (thisMonthUsers - lastMonthUsers) / lastMonthUsers) * 100;

        return AnalyticsResponse.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .newUsersToday(newUsersToday)
                .usersByType(usersByType)
                .enrollmentsByCourse(enrollmentsByCourse)
                .dailyRegistrations(dailyRegistrations)
                .growthPercentage(growthPercentage)
                .averageDailyActivity(0.0) // Would calculate from activity logs
                .build();
    }

    @Override
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public Page<UserResponse> getInactiveUsers(Pageable pageable) {
        log.debug("Fetching inactive users");

        Page<User> inactiveUsers = userRepository.findAllActive(false, pageable);

        return inactiveUsers.map(UserResponse::fromEntity);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public void impersonateUser(String userId, String adminId) {

        UUID adminUUID = UUID.fromString(adminId);
        UUID userUUID = UUID.fromString(userId);

        User admin = userRepository.findById(adminUUID)
                .orElseThrow(() -> new UserNotFoundException("Admin not found: " + adminId));

        User user = userRepository.findById(userUUID)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        if (admin.getUserType() == User.UserType.ADMIN &&
                (user.getUserType() == User.UserType.ADMIN ||
                        user.getUserType() == User.UserType.ROOT_ADMIN)) {
            throw new UnauthorizedAccessException(
                    "ADMIN cannot impersonate other ADMINS or ROOT_ADMIN"
            );
        }

        log.info("Admin {} successfully impersonated user {}", adminId, userId);
    }

    @Override
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public void exportUsers(LocalDate startDate, LocalDate endDate, String format) {
        log.info("Exporting users from {} to {} in {} format", startDate, endDate, format);
        // Implementation would generate CSV/Excel file
    }

    @Override
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public void sendBulkNotification(String subject, String message, String userType) {
        log.info("Sending bulk notification to {} users: {}", userType, subject);
        // Implementation would send notifications
    }
}