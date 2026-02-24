package com.Admin_UI.service;

import com.Admin_UI.config.GatewayConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class GatewayService {

    @Autowired
    @Qualifier("gatewayWebClient")
    private WebClient webClient;

    @Autowired
    private GatewayConfig gatewayConfig;

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    // =================== GENERIC METHODS ===================
    public <T> Mono<T> get(String endpoint, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return webClient.get()
                .uri(endpoint)
                .headers(headers -> addAuthHeader(headers, authentication))
                .retrieve()
                .onStatus(status -> status.is4xxClientError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(new RuntimeException("Client error: " + response.statusCode() + " - " + error))))
                .onStatus(status -> status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(new RuntimeException("Server error: " + response.statusCode() + " - " + error))))
                .bodyToMono(responseType);
    }

    public <T, R> Mono<R> post(String endpoint, T requestBody, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return webClient.post()
                .uri(endpoint)
                .headers(headers -> addAuthHeader(headers, authentication))
                .bodyValue(requestBody != null ? requestBody : new Object())
                .retrieve()
                .onStatus(status -> status.is4xxClientError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(new RuntimeException("Client error: " + response.statusCode() + " - " + error))))
                .onStatus(status -> status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(new RuntimeException("Server error: " + response.statusCode() + " - " + error))))
                .bodyToMono(responseType);
    }

    public <T, R> Mono<R> put(String endpoint, T requestBody, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return webClient.put()
                .uri(endpoint)
                .headers(headers -> addAuthHeader(headers, authentication))
                .bodyValue(requestBody != null ? requestBody : new Object())
                .retrieve()
                .onStatus(status -> status.is4xxClientError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(new RuntimeException("Client error: " + response.statusCode() + " - " + error))))
                .onStatus(status -> status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(new RuntimeException("Server error: " + response.statusCode() + " - " + error))))
                .bodyToMono(responseType);
    }

    public Mono<Void> delete(String endpoint, OAuth2AuthenticationToken authentication) {
        return webClient.delete()
                .uri(endpoint)
                .headers(headers -> addAuthHeader(headers, authentication))
                .retrieve()
                .onStatus(status -> status.is4xxClientError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(new RuntimeException("Client error: " + response.statusCode() + " - " + error))))
                .onStatus(status -> status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(new RuntimeException("Server error: " + response.statusCode() + " - " + error))))
                .bodyToMono(Void.class);
    }

    private void addAuthHeader(HttpHeaders headers, OAuth2AuthenticationToken authentication) {
        if (authentication != null) {
            OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                    authentication.getAuthorizedClientRegistrationId(),
                    authentication.getName());

            if (authorizedClient != null && authorizedClient.getAccessToken() != null) {
                headers.setBearerAuth(authorizedClient.getAccessToken().getTokenValue());
            }
        }
    }

    // =================== DASHBOARD METHODS ===================
    public Mono<Object> getAdminDashboardStats(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/admin/dashboard", Object.class, authentication);
    }

    public Mono<Object> getInstructorDashboardStats(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/instructor/dashboard", Object.class, authentication);
    }

    public Mono<Object> getStudentDashboardStats(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/student/dashboard", Object.class, authentication);
    }

    // =================== USER SERVICE (api/v1/users) ===================
    public <T> Mono<T> getAllUsers(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint(), responseType, authentication);
    }

    public <T> Mono<T> getUserById(String userId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUserByIdEndpoint(userId), responseType, authentication);
    }

    public <T, R> Mono<R> createUser(T userData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getUsersEndpoint(), userData, responseType, authentication);
    }

    public <T, R> Mono<R> updateUser(String userId, T userData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getUserByIdEndpoint(userId), userData, responseType, authentication);
    }

    public Mono<Void> deleteUser(String userId, OAuth2AuthenticationToken authentication) {
        return delete(gatewayConfig.getUserByIdEndpoint(userId), authentication);
    }

    public Mono<Object> getUserStats(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/stats", Object.class, authentication);
    }

    public Mono<Void> resetUserPassword(String userId, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getUserByIdEndpoint(userId) + "/reset-password", null, Void.class, authentication);
    }

    public <T> Mono<T> getUserActivity(String userId, int limit, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUserByIdEndpoint(userId) + "/activity?limit=" + limit, responseType, authentication);
    }

    public <T> Mono<T> getUserPermissions(String userId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUserByIdEndpoint(userId) + "/permissions", responseType, authentication);
    }

    public <T, R> Mono<R> updateUserPermissions(String userId, T permissions, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getUserByIdEndpoint(userId) + "/permissions", permissions, responseType, authentication);
    }

    public Mono<Object> getCurrentUser(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/me", Object.class, authentication);
    }

    // =================== ROLE METHODS (via user service) ===================
    public <T> Mono<T> getAllRoles(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/roles", responseType, authentication);
    }

    public <T> Mono<T> getRoleById(String roleId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/roles/" + roleId, responseType, authentication);
    }

    public <T, R> Mono<R> createRole(T roleData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getUsersEndpoint() + "/roles", roleData, responseType, authentication);
    }

    public <T, R> Mono<R> updateRole(String roleId, T roleData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getUsersEndpoint() + "/roles/" + roleId, roleData, responseType, authentication);
    }

    public Mono<Void> deleteRole(String roleId, OAuth2AuthenticationToken authentication) {
        return delete(gatewayConfig.getUsersEndpoint() + "/roles/" + roleId, authentication);
    }

    public Mono<Object> getRoleStats(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/roles/stats", Object.class, authentication);
    }

    public <T> Mono<T> getAllPermissions(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/permissions", responseType, authentication);
    }

    // =================== COURSE SERVICE (api/courses) ===================
    public <T> Mono<T> getAllCourses(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCoursesEndpoint(), responseType, authentication);
    }

    public <T> Mono<T> getCourseById(String courseId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCourseByIdEndpoint(courseId), responseType, authentication);
    }

    public <T, R> Mono<R> createCourse(T courseData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getCoursesEndpoint(), courseData, responseType, authentication);
    }

    public <T, R> Mono<R> updateCourse(String courseId, T courseData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getCourseByIdEndpoint(courseId), courseData, responseType, authentication);
    }

    public Mono<Void> deleteCourse(String courseId, OAuth2AuthenticationToken authentication) {
        return delete(gatewayConfig.getCourseByIdEndpoint(courseId), authentication);
    }

    public <T> Mono<T> getStudentCourses(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCoursesEndpoint() + "/student", responseType, authentication);
    }

    public <T> Mono<T> getInstructorCourses(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCoursesEndpoint() + "/instructor", responseType, authentication);
    }

    public Mono<Object> getInstructorCourseStats(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCoursesEndpoint() + "/instructor/stats", Object.class, authentication);
    }

    public <T> Mono<T> getTopCourses(int limit, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCoursesEndpoint() + "/top?limit=" + limit, responseType, authentication);
    }

    // =================== ENROLLMENT METHODS ===================
    public <T> Mono<T> getEnrollments(String status, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCoursesEndpoint() + "/enrollments?status=" + status, responseType, authentication);
    }

    public <T> Mono<T> getEnrollmentStats(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCoursesEndpoint() + "/enrollments/stats", responseType, authentication);
    }

    public <T, R> Mono<R> enrollInCourse(String courseId, T enrollmentData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getCoursesEndpoint() + "/enrollments", enrollmentData, responseType, authentication);
    }

    // =================== PROGRESS METHODS ===================
    public <T> Mono<T> getCourseProgress(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getCoursesEndpoint() + "/progress", responseType, authentication);
    }

    public Mono<Object> getStudentProgress(String studentId, String courseId, OAuth2AuthenticationToken authentication) {
        String url = gatewayConfig.getCoursesEndpoint() + "/progress/student/" + studentId;
        if (courseId != null && !courseId.isEmpty()) {
            url += "?courseId=" + courseId;
        }
        return get(url, Object.class, authentication);
    }

    // =================== ASSESSMENT SERVICE (api/assessments) ===================
    public <T> Mono<T> getAssessments(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAssessmentsEndpoint(), responseType, authentication);
    }

    public <T> Mono<T> getAssessmentStats(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAssessmentsEndpoint() + "/stats", responseType, authentication);
    }

    public <T> Mono<T> getUpcomingDeadlines(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAssessmentsEndpoint() + "/upcoming", responseType, authentication);
    }

    public <T> Mono<T> getPendingAssessments(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAssessmentsEndpoint() + "/pending", responseType, authentication);
    }

    public <T> Mono<T> getInstructorAssessments(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAssessmentsEndpoint() + "/instructor", responseType, authentication);
    }

    public <T> Mono<T> getAssessmentById(String assessmentId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAssessmentByIdEndpoint(assessmentId), responseType, authentication);
    }

    public <T, R> Mono<R> submitAssessment(String assessmentId, T submissionData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getAssessmentByIdEndpoint(assessmentId) + "/submit", submissionData, responseType, authentication);
    }

    public <T> Mono<T> getAssessmentSubmissions(String assessmentId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAssessmentByIdEndpoint(assessmentId) + "/submissions", responseType, authentication);
    }

    public <T, R> Mono<R> createAssessment(T assessmentData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getAssessmentsEndpoint(), assessmentData, responseType, authentication);
    }

    public Mono<Void> gradeSubmission(String assessmentId, String submissionId, int score, String feedback, OAuth2AuthenticationToken authentication) {
        GradeRequest request = new GradeRequest(score, feedback);
        return post(gatewayConfig.getAssessmentByIdEndpoint(assessmentId) + "/submissions/" + submissionId + "/grade",
                request, Void.class, authentication);
    }

    public Mono<Void> updateTaskStatus(String taskId, boolean completed, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getAssessmentsEndpoint() + "/tasks/" + taskId, new TaskUpdateRequest(completed), Void.class, authentication);
    }

    public Mono<Void> deleteAssessment(String assessmentId, OAuth2AuthenticationToken authentication) {
        return delete(gatewayConfig.getAssessmentByIdEndpoint(assessmentId), authentication);
    }

    // =================== DISCUSSION SERVICE (api/forums) ===================
    public <T> Mono<T> getDiscussions(String courseId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        String endpoint = courseId != null && !courseId.isEmpty()
                ? gatewayConfig.getForumsEndpoint() + "?courseId=" + courseId
                : gatewayConfig.getForumsEndpoint();
        return get(endpoint, responseType, authentication);
    }

    public <T> Mono<T> getDiscussionById(String discussionId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getForumByIdEndpoint(discussionId), responseType, authentication);
    }

    public <T, R> Mono<R> createDiscussion(T discussionData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getForumsEndpoint(), discussionData, responseType, authentication);
    }

    public <T, R> Mono<R> addComment(String discussionId, T commentData, Class<R> responseType, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getForumByIdEndpoint(discussionId) + "/comments", commentData, responseType, authentication);
    }

    public <T> Mono<T> getDiscussionActivity(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getForumsEndpoint() + "/recent-activity", responseType, authentication);
    }

    public <T> Mono<T> getPopularTopics(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getForumsEndpoint() + "/popular-topics", responseType, authentication);
    }

    public <T> Mono<T> getUnreadDiscussionCount(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getForumsEndpoint() + "/unread/count", responseType, authentication);
    }

    // =================== NOTIFICATION SERVICE (api/v1/notifications) ===================
    public <T> Mono<T> getUserNotifications(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getNotificationsEndpoint(), responseType, authentication);
    }

    public <T> Mono<T> getUnreadNotificationCount(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getNotificationsEndpoint() + "/unread/count", responseType, authentication);
    }

    public <T> Mono<T> markNotificationAsRead(String notificationId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getNotificationByIdEndpoint(notificationId) + "/read", null, responseType, authentication);
    }

    public Mono<Void> markAllNotificationsAsRead(OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getNotificationsEndpoint() + "/read-all", null, Void.class, authentication);
    }

    // =================== ANALYTICS SERVICE (/analytics) ===================
    public <T> Mono<T> getRecentActivity(String type, int limit, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/activity/recent?type=" + type + "&limit=" + limit, responseType, authentication);
    }

    public <T> Mono<T> getSystemAnalytics(String type, String period, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/system?type=" + type + "&period=" + period, responseType, authentication);
    }

    public Mono<Object> getUserAnalytics(String userId, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/user/" + userId, Object.class, authentication);
    }

    public <T> Mono<T> getUserAnalyticsByType(String type, String period, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/user?type=" + type + "&period=" + period, responseType, authentication);
    }

    public <T> Mono<T> getCourseAnalyticsById(String courseId, String period, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/course/" + courseId + "?period=" + period, responseType, authentication);
    }

    public <T> Mono<T> getCourseAnalyticsByType(String type, String period, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/courses?type=" + type + "&period=" + period, responseType, authentication);
    }

    public Mono<Object> getInstructorAnalytics(String period, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/instructor?period=" + period, Object.class, authentication);
    }

    // =================== STUDENT SPECIFIC METHODS ===================
    public <T> Mono<T> getInstructorStudents(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/instructor/students", responseType, authentication);
    }

    public Mono<Object> getStudentStats(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/students/stats", Object.class, authentication);
    }

    // =================== AUDIT LOGS (via analytics service) ===================
    public <T> Mono<T> getAuditLogs(String dateRange, String eventType, String user, int page, int size, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        StringBuilder url = new StringBuilder(gatewayConfig.getAnalyticsEndpoint() + "/audit-logs?");
        url.append("dateRange=").append(dateRange);
        url.append("&eventType=").append(eventType);
        url.append("&page=").append(page);
        url.append("&size=").append(size);
        if (user != null && !user.isEmpty()) {
            url.append("&user=").append(user);
        }
        return get(url.toString(), responseType, authentication);
    }

    public <T> Mono<T> getAuditLogById(String logId, Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/audit-logs/" + logId, responseType, authentication);
    }

    public Mono<Object> getAuditLogStats(OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/audit-logs/stats", Object.class, authentication);
    }

    // =================== SYSTEM SETTINGS (via user service) ===================
    public <T> Mono<T> getSystemSettings(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/settings", responseType, authentication);
    }

    public <T, R> Mono<R> updateSystemSettings(T settingsData, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getUsersEndpoint() + "/settings", settingsData, null, authentication);
    }

    public <T, R> Mono<R> updateSecuritySettings(T settingsData, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getUsersEndpoint() + "/settings/security", settingsData, null, authentication);
    }

    public <T, R> Mono<R> updateEmailSettings(T settingsData, OAuth2AuthenticationToken authentication) {
        return put(gatewayConfig.getUsersEndpoint() + "/settings/email", settingsData, null, authentication);
    }

    public <T, R> Mono<R> testEmailSettings(T settingsData, OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getUsersEndpoint() + "/settings/email/test", settingsData, null, authentication);
    }

    public <T> Mono<T> getApiKeys(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getUsersEndpoint() + "/settings/api-keys", responseType, authentication);
    }

    public Mono<String> generateApiKey(String name, OAuth2AuthenticationToken authentication) {
        GenerateApiKeyRequest request = new GenerateApiKeyRequest(name);
        return post(gatewayConfig.getUsersEndpoint() + "/settings/api-keys/generate", request, String.class, authentication);
    }

    public Mono<Void> revokeApiKey(String keyId, OAuth2AuthenticationToken authentication) {
        return delete(gatewayConfig.getUsersEndpoint() + "/settings/api-keys/" + keyId, authentication);
    }

    // =================== MAINTENANCE (via analytics service) ===================
    public Mono<Void> clearSystemCache(OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getAnalyticsEndpoint() + "/maintenance/clear-cache", null, Void.class, authentication);
    }

    public Mono<Void> createDatabaseBackup(OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getAnalyticsEndpoint() + "/maintenance/backup", null, Void.class, authentication);
    }

    public Mono<Void> restartSystem(OAuth2AuthenticationToken authentication) {
        return post(gatewayConfig.getAnalyticsEndpoint() + "/maintenance/restart", null, Void.class, authentication);
    }

    // =================== REPORT METHODS (via analytics service) ===================
    public <T> Mono<T> getAvailableReports(Class<T> responseType, OAuth2AuthenticationToken authentication) {
        return get(gatewayConfig.getAnalyticsEndpoint() + "/reports", responseType, authentication);
    }

    // =================== AUTH SERVICE (/auth) ===================
    public <T, R> Mono<R> registerUser(T userData, Class<R> responseType) {
        return webClient.post()
                .uri(gatewayConfig.getAuthEndpoint() + "/register")
                .bodyValue(userData)
                .retrieve()
                .bodyToMono(responseType);
    }

    public <T, R> Mono<R> login(T credentials, Class<R> responseType) {
        return webClient.post()
                .uri(gatewayConfig.getAuthEndpoint() + "/login")
                .bodyValue(credentials)
                .retrieve()
                .bodyToMono(responseType);
    }

    // =================== DTO CLASSES ===================
    public static class EnrollmentRequest {
        private String courseId;

        public EnrollmentRequest() {}

        public EnrollmentRequest(String courseId) {
            this.courseId = courseId;
        }

        public String getCourseId() { return courseId; }
        public void setCourseId(String courseId) { this.courseId = courseId; }
    }

    public static class GenerateApiKeyRequest {
        private String name;

        public GenerateApiKeyRequest() {}

        public GenerateApiKeyRequest(String name) {
            this.name = name;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    public static class PermissionUpdateRequest {
        private java.util.List<String> permissions;

        public PermissionUpdateRequest() {}

        public PermissionUpdateRequest(java.util.List<String> permissions) {
            this.permissions = permissions;
        }

        public java.util.List<String> getPermissions() { return permissions; }
        public void setPermissions(java.util.List<String> permissions) { this.permissions = permissions; }
    }

    public static class PasswordResetRequest {
        private String email;

        public PasswordResetRequest() {}

        public PasswordResetRequest(String email) {
            this.email = email;
        }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public static class RoleAssignmentRequest {
        private String userId;
        private String roleId;

        public RoleAssignmentRequest() {}

        public RoleAssignmentRequest(String userId, String roleId) {
            this.userId = userId;
            this.roleId = roleId;
        }

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public String getRoleId() { return roleId; }
        public void setRoleId(String roleId) { this.roleId = roleId; }
    }

    public static class GradeRequest {
        private int score;
        private String feedback;

        public GradeRequest() {}

        public GradeRequest(int score, String feedback) {
            this.score = score;
            this.feedback = feedback;
        }

        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
        public String getFeedback() { return feedback; }
        public void setFeedback(String feedback) { this.feedback = feedback; }
    }

    public static class TaskUpdateRequest {
        private boolean completed;

        public TaskUpdateRequest() {}

        public TaskUpdateRequest(boolean completed) {
            this.completed = completed;
        }

        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }
    }
}