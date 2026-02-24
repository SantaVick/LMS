package com.Admin_UI.controller;

import com.Admin_UI.service.GatewayService;
import com.Admin_UI.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private GatewayService gatewayService;

    @Autowired
    private SessionService sessionService;

    // =================== PAGE RENDERING ENDPOINTS (Return HTML) ===================

    @GetMapping("/dashboard")
    public String studentDashboard(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Student Dashboard");
        return "student/student-dashboard";
    }

    @GetMapping("/courses")
    public String myCourses(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "My Courses");
        return "student/my-courses";
    }

    @GetMapping("/courses/{id}")
    public String courseDetail(@PathVariable String id,
                               Model model,
                               OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Course Details");
        model.addAttribute("courseId", id);
        return "student/course-detail";
    }

    @GetMapping("/courses/{id}/content")
    public String courseContent(@PathVariable String id,
                                Model model,
                                OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Course Content");
        model.addAttribute("courseId", id);
        return "student/course-content";
    }

    @GetMapping("/enrollments")
    public String enrollments(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "My Enrollments");
        return "student/enrollments";
    }

    @GetMapping("/assessments")
    public String assessments(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Assessments");
        return "student/assessments";
    }

    @GetMapping("/assessments/{id}")
    public String assessmentDetail(@PathVariable String id,
                                   Model model,
                                   OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Assessment Details");
        model.addAttribute("assessmentId", id);
        return "student/assessment-detail";
    }

    @GetMapping("/assessments/{id}/take")
    public String takeAssessment(@PathVariable String id,
                                 Model model,
                                 OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Take Assessment");
        model.addAttribute("assessmentId", id);
        return "student/take-assessment";
    }

    @GetMapping("/assessments/{id}/feedback")
    public String assessmentFeedback(@PathVariable String id,
                                     Model model,
                                     OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Assessment Feedback");
        model.addAttribute("assessmentId", id);
        return "student/assessment-feedback";
    }

    @GetMapping("/discussions")
    public String discussions(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Discussions");
        return "student/discussions";
    }

    @GetMapping("/discussions/{id}")
    public String discussionDetail(@PathVariable String id,
                                   Model model,
                                   OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Discussion");
        model.addAttribute("discussionId", id);
        return "student/discussion-detail";
    }

    @GetMapping("/analytics")
    public String analytics(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "My Analytics");
        return "student/analytics";
    }

    @GetMapping("/progress")
    public String progress(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "My Progress");
        return "student/progress";
    }

    @GetMapping("/profile")
    public String profile(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "My Profile");
        return "student/profile";
    }

    @GetMapping("/notifications")
    public String notifications(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Notifications");
        return "student/notifications";
    }

    @GetMapping("/settings")
    public String settings(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Settings");
        return "student/settings";
    }

    // =================== API ENDPOINTS (Return JSON) ===================

    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public Mono<Map<String, Object>> getDashboardStatsApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getStudentDashboardStats(auth)
                .map(stats -> {
                    if (stats instanceof Map) {
                        return (Map<String, Object>) stats;
                    }
                    // Default mock data
                    return Map.of(
                            "coursesInProgress", 3,
                            "completedCourses", 2,
                            "averageGrade", 85.5,
                            "pendingAssignments", 4,
                            "upcomingDeadlines", 2,
                            "totalStudyHours", 45,
                            "achievements", 5,
                            "currentRank", "Silver Learner"
                    );
                });
    }

    @GetMapping("/api/courses")
    @ResponseBody
    public Mono<Object> getMyCoursesApi(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            OAuth2AuthenticationToken auth) {

        return gatewayService.getStudentCourses(Object[].class, auth)
                .map(result -> {
                    Map<String, Object> response = new HashMap<>();
                    if (result instanceof Object[]) {
                        Object[] courses = (Object[]) result;
                        response.put("content", courses);
                        response.put("totalElements", courses.length);
                        response.put("totalPages", 1);
                        response.put("number", page);
                        response.put("size", size);
                    } else {
                        response.put("content", result);
                    }
                    return response;
                });
    }

    @GetMapping("/api/courses/{id}")
    @ResponseBody
    public Mono<Object> getCourseByIdApi(@PathVariable String id, OAuth2AuthenticationToken auth) {
        return gatewayService.getCourseById(id, Object.class, auth);
    }





    @GetMapping("/api/enrollments")
    @ResponseBody
    public Mono<Object> getEnrollmentsApi(
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            OAuth2AuthenticationToken auth) {

        return gatewayService.getEnrollments(status, Object[].class, auth)
                .map(result -> {
                    Map<String, Object> response = new HashMap<>();
                    if (result instanceof Object[]) {
                        Object[] enrollments = (Object[]) result;
                        response.put("content", enrollments);
                        response.put("totalElements", enrollments.length);
                        response.put("totalPages", 1);
                        response.put("number", page);
                        response.put("size", size);
                    } else {
                        response.put("content", result);
                    }
                    return response;
                });
    }

    @GetMapping("/api/enrollments/stats")
    @ResponseBody
    public Mono<Map<String, Object>> getEnrollmentStatsApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getEnrollmentStats(Object.class, auth)
                .map(stats -> {
                    if (stats instanceof Map) {
                        return (Map<String, Object>) stats;
                    }
                    return Map.of(
                            "active", 3,
                            "completed", 2,
                            "dropped", 0,
                            "pending", 1
                    );
                });
    }

    @GetMapping("/api/assessments")
    @ResponseBody
    public Mono<Object> getAssessmentsApi(
            @RequestParam(required = false) String courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            OAuth2AuthenticationToken auth) {

        return gatewayService.getAssessments(Object[].class, auth)
                .map(result -> {
                    Map<String, Object> response = new HashMap<>();
                    if (result instanceof Object[]) {
                        Object[] assessments = (Object[]) result;
                        response.put("content", assessments);
                        response.put("totalElements", assessments.length);
                        response.put("totalPages", 1);
                        response.put("number", page);
                        response.put("size", size);
                    } else {
                        response.put("content", result);
                    }
                    return response;
                });
    }

    @GetMapping("/api/assessments/{id}")
    @ResponseBody
    public Mono<Object> getAssessmentByIdApi(@PathVariable String id, OAuth2AuthenticationToken auth) {
        return gatewayService.getAssessmentById(id, Object.class, auth);
    }

    @PostMapping("/api/assessments/{id}/submit")
    @ResponseBody
    public Mono<Object> submitAssessmentApi(
            @PathVariable String id,
            @RequestBody Map<String, Object> submission,
            OAuth2AuthenticationToken auth) {
        return gatewayService.submitAssessment(id, submission, Object.class, auth);
    }

    @GetMapping("/api/assessments/stats")
    @ResponseBody
    public Mono<Map<String, Object>> getAssessmentStatsApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getAssessmentStats(Object.class, auth)
                .map(stats -> {
                    if (stats instanceof Map) {
                        return (Map<String, Object>) stats;
                    }
                    return Map.of(
                            "total", 8,
                            "completed", 5,
                            "pending", 3,
                            "averageScore", 82.5,
                            "highestScore", 98,
                            "lowestScore", 65
                    );
                });
    }

    @GetMapping("/api/discussions")
    @ResponseBody
    public Mono<Object> getDiscussionsApi(
            @RequestParam(required = false) String courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            OAuth2AuthenticationToken auth) {

        return gatewayService.getDiscussions(courseId, Object[].class, auth)
                .map(result -> {
                    Map<String, Object> response = new HashMap<>();
                    if (result instanceof Object[]) {
                        Object[] discussions = (Object[]) result;
                        response.put("content", discussions);
                        response.put("totalElements", discussions.length);
                        response.put("totalPages", 1);
                        response.put("number", page);
                        response.put("size", size);
                    } else {
                        response.put("content", result);
                    }
                    return response;
                });
    }

    @GetMapping("/api/discussions/{id}")
    @ResponseBody
    public Mono<Object> getDiscussionByIdApi(@PathVariable String id, OAuth2AuthenticationToken auth) {
        return gatewayService.getDiscussionById(id, Object.class, auth);
    }

    @GetMapping("/api/discussions/activity")
    @ResponseBody
    public Mono<Object> getDiscussionActivityApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getDiscussionActivity(Object.class, auth);
    }

    @GetMapping("/api/discussions/topics/popular")
    @ResponseBody
    public Mono<Object> getPopularTopicsApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getPopularTopics(Object.class, auth);
    }

    @PostMapping("/api/discussions")
    @ResponseBody
    public Mono<Object> createDiscussionApi(@RequestBody Map<String, Object> discussionData, OAuth2AuthenticationToken auth) {
        return gatewayService.createDiscussion(discussionData, Object.class, auth);
    }

    @PostMapping("/api/discussions/{id}/comments")
    @ResponseBody
    public Mono<Object> addCommentApi(
            @PathVariable String id,
            @RequestBody Map<String, String> request,
            OAuth2AuthenticationToken auth) {
        return gatewayService.addComment(id, request.get("content"), Object.class, auth);
    }



    @GetMapping("/api/analytics/{type}")
    @ResponseBody
    public Mono<Object> getAnalyticsApi(
            @PathVariable String type,
            @RequestParam(defaultValue = "month") String period,
            OAuth2AuthenticationToken auth) {
        return gatewayService.getUserAnalyticsByType(type, period, Object.class, auth);
    }

    @GetMapping("/api/analytics/progress")
    @ResponseBody
    public Mono<Object> getLearningProgressApi(
            @RequestParam(defaultValue = "month") String period,
            OAuth2AuthenticationToken auth) {
        return gatewayService.getUserAnalyticsByType("progress", period, Object.class, auth);
    }

    @GetMapping("/api/progress")
    @ResponseBody
    public Mono<Object> getOverallProgressApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getCourseProgress(Object.class, auth);
    }

    @GetMapping("/api/notifications")
    @ResponseBody
    public Mono<Object> getNotificationsApi(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            OAuth2AuthenticationToken auth) {

        return gatewayService.getUserNotifications(Object[].class, auth)
                .map(result -> {
                    Map<String, Object> response = new HashMap<>();
                    if (result instanceof Object[]) {
                        Object[] notifications = (Object[]) result;
                        response.put("content", notifications);
                        response.put("totalElements", notifications.length);
                        response.put("totalPages", 1);
                        response.put("number", page);
                        response.put("size", size);
                    } else {
                        response.put("content", result);
                    }
                    return response;
                });
    }

    @PutMapping("/api/notifications/{id}/read")
    @ResponseBody
    public Mono<String> markNotificationAsReadApi(@PathVariable String id, OAuth2AuthenticationToken auth) {
        return gatewayService.markNotificationAsRead(id, Object.class, auth)
                .thenReturn("Notification marked as read");
    }

    @PutMapping("/api/notifications/read-all")
    @ResponseBody
    public Mono<String> markAllNotificationsAsReadApi(OAuth2AuthenticationToken auth) {
        return gatewayService.markAllNotificationsAsRead(auth)
                .thenReturn("All notifications marked as read");
    }

    @GetMapping("/api/profile")
    @ResponseBody
    public Mono<Object> getProfileApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getCurrentUser(auth);
    }

}