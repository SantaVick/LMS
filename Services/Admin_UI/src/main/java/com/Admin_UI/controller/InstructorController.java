package com.Admin_UI.controller;

import com.Admin_UI.service.GatewayService;
import com.Admin_UI.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/instructor")
@RequiredArgsConstructor
public class InstructorController {

    private final GatewayService gatewayService;
    private final SessionService sessionService;

    // ================= DASHBOARD =================
    @GetMapping("/dashboard")
    public String instructorDashboard(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object stats = gatewayService.getInstructorDashboardStats(auth).block();
            Object courses = gatewayService.getInstructorCourses(Object[].class, auth).block();
            Object recentActivity = gatewayService.getRecentActivity("instructor", 10, Object[].class, auth).block();
            Object pendingTasks = gatewayService.getPendingAssessments(Object[].class, auth).block();
            Object notifications = gatewayService.getUserNotifications(Object[].class, auth).block();

            model.addAttribute("stats", stats);
            model.addAttribute("courses", courses);
            model.addAttribute("recentActivity", recentActivity);
            model.addAttribute("pendingTasks", pendingTasks);
            model.addAttribute("notifications", notifications);
        } catch (Exception e) {
            model.addAttribute("error", "Failed to load dashboard: " + e.getMessage());
        }

        model.addAttribute("pageTitle", "Instructor Dashboard");
        return "dashboard/instructor-dashboard";
    }

    // ================= COURSES =================
    @GetMapping("/courses")
    public String manageCourses(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object courses = gatewayService.getInstructorCourses(Object[].class, auth).block();
            Object stats = gatewayService.getInstructorCourseStats(auth).block();

            model.addAttribute("courses", courses);
            model.addAttribute("stats", stats);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Manage Courses");
        return "instructor/manage-courses";
    }

    @GetMapping("/courses/create")
    public String createCourseForm(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Create Course");
        return "instructor/create-course";
    }

    @PostMapping("/courses/create")
    @ResponseBody
    public String createCourse(@RequestBody Object courseData, OAuth2AuthenticationToken auth) {
        try {
            gatewayService.createCourse(courseData, Object.class, auth).block();
            return "Course created successfully";
        } catch (Exception e) {
            return "Failed to create course: " + e.getMessage();
        }
    }

    @GetMapping("/courses/{id}/edit")
    public String courseEditor(@PathVariable String id,
                               Model model,
                               OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object course = gatewayService.getCourseById(id, Object.class, auth).block();
            model.addAttribute("course", course);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Edit Course");
        return "instructor/course-editor";
    }

    @PutMapping("/courses/{id}")
    @ResponseBody
    public String updateCourse(@PathVariable String id,
                               @RequestBody Object courseData,
                               OAuth2AuthenticationToken auth) {
        try {
            gatewayService.updateCourse(id, courseData, Object.class, auth).block();
            return "Course updated successfully";
        } catch (Exception e) {
            return "Failed to update course: " + e.getMessage();
        }
    }

    @DeleteMapping("/courses/{id}")
    @ResponseBody
    public String deleteCourse(@PathVariable String id,
                               OAuth2AuthenticationToken auth) {
        try {
            gatewayService.deleteCourse(id, auth).block();
            return "Course deleted successfully";
        } catch (Exception e) {
            return "Failed to delete course: " + e.getMessage();
        }
    }

    @GetMapping("/courses/stats")
    @ResponseBody
    public Object getCourseStats(OAuth2AuthenticationToken auth) {
        try {
            return gatewayService.getInstructorCourseStats(auth).block();
        } catch (Exception e) {
            return "Failed to load stats: " + e.getMessage();
        }
    }

    // ================= ASSESSMENTS =================
    @GetMapping("/assessments")
    public String manageAssessments(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object assessments = gatewayService.getInstructorAssessments(Object[].class, auth).block();
            Object stats = gatewayService.getAssessmentStats(Object.class, auth).block();

            model.addAttribute("assessments", assessments);
            model.addAttribute("stats", stats);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Manage Assessments");
        return "instructor/manage-assessments";
    }

    @GetMapping("/assessments/create")
    public String createAssessmentForm(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Create Assessment");
        return "instructor/create-assessments";
    }

    @PostMapping("/assessments/create")
    @ResponseBody
    public String createAssessment(@RequestBody Object assessmentData, OAuth2AuthenticationToken auth) {
        try {
            gatewayService.createAssessment(assessmentData, Object.class, auth).block();
            return "Assessment created successfully";
        } catch (Exception e) {
            return "Failed to create assessment: " + e.getMessage();
        }
    }

    @GetMapping("/assessments/{id}/submissions")
    @ResponseBody
    public Object getAssessmentSubmissions(@PathVariable String id, OAuth2AuthenticationToken auth) {
        try {
            return gatewayService.getAssessmentSubmissions(id, Object[].class, auth).block();
        } catch (Exception e) {
            return "Failed to load submissions: " + e.getMessage();
        }
    }

    @PostMapping("/assessments/{id}/grade")
    @ResponseBody
    public String gradeSubmission(@PathVariable String id,
                                  @RequestParam String submissionId,
                                  @RequestParam int score,
                                  @RequestParam(required = false) String feedback,
                                  OAuth2AuthenticationToken auth) {
        try {
            gatewayService.gradeSubmission(id, submissionId, score, feedback, auth).block();
            return "Grade submitted successfully";
        } catch (Exception e) {
            return "Failed to submit grade: " + e.getMessage();
        }
    }

    // ================= STUDENTS =================
    @GetMapping("/students")
    public String manageStudents(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object students = gatewayService.getInstructorStudents(Object[].class, auth).block();
            Object stats = gatewayService.getStudentStats(auth).block();

            model.addAttribute("students", students);
            model.addAttribute("stats", stats);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "My Students");
        return "instructor/student-progress";
    }

    @GetMapping("/students/{id}/progress")
    public String studentProgress(@PathVariable String id,
                                  @RequestParam(required = false) String courseId,
                                  Model model,
                                  OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object progress = gatewayService.getStudentProgress(id, courseId, auth).block();
            model.addAttribute("progress", progress);
            model.addAttribute("studentId", id);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Student Progress");
        return "instructor/student-progress";
    }

    // ================= ANALYTICS =================
    @GetMapping("/analytics")
    public String instructorAnalytics(Model model,
                                      @RequestParam(defaultValue = "month") String period,
                                      OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object analytics = gatewayService.getInstructorAnalytics(period, auth).block();
            Object courses = gatewayService.getInstructorCourses(Object[].class, auth).block();

            model.addAttribute("analytics", analytics);
            model.addAttribute("courses", courses);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Teaching Analytics");
        return "instructor/instructor-analytics";
    }

    @GetMapping("/analytics/course/{id}")
    public String courseAnalytics(@PathVariable String id,
                                  @RequestParam(defaultValue = "month") String period,
                                  Model model,
                                  OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object analytics = gatewayService.getCourseAnalyticsById(id, period, Object.class, auth).block();
            model.addAttribute("analytics", analytics);
            model.addAttribute("courseId", id);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Course Analytics");
        return "instructor/instructor-analytics";
    }

    // ================= NOTIFICATIONS =================
    @GetMapping("/notifications")
    public String instructorNotifications(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object notifications = gatewayService.getUserNotifications(Object[].class, auth).block();
            Object unreadCount = gatewayService.getUnreadNotificationCount(Object.class, auth).block();

            model.addAttribute("notifications", notifications);
            model.addAttribute("unreadCount", unreadCount);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Notifications");
        return "instructor/instructor-notifications";
    }

    @PutMapping("/notifications/{id}/read")
    @ResponseBody
    public String markNotificationAsRead(@PathVariable String id, OAuth2AuthenticationToken auth) {
        try {
            gatewayService.markNotificationAsRead(id, Object.class, auth).block();
            return "Notification marked as read";
        } catch (Exception e) {
            return "Failed to mark notification: " + e.getMessage();
        }
    }

    @PutMapping("/notifications/read-all")
    @ResponseBody
    public String markAllNotificationsAsRead(OAuth2AuthenticationToken auth) {
        try {
            gatewayService.markAllNotificationsAsRead(auth).block();
            return "All notifications marked as read";
        } catch (Exception e) {
            return "Failed to mark notifications: " + e.getMessage();
        }
    }

    // ================= PROGRESS =================
    @GetMapping("/progress")
    public String studentProgressOverview(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object courses = gatewayService.getInstructorCourses(Object[].class, auth).block();
            Object progress = gatewayService.getCourseProgress(Object.class, auth).block();

            model.addAttribute("courses", courses);
            model.addAttribute("progress", progress);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Student Progress");
        return "instructor/student-progress";
    }
    // ================= DISCUSSIONS =================
    @GetMapping("/discussions")
    public String instructorDiscussions(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);

        try {
            Object topics = gatewayService.getDiscussions(null, Object[].class, auth).block();
            Object stats = gatewayService.getDiscussionActivity(Object.class, auth).block();

            model.addAttribute("topics", topics);
            model.addAttribute("stats", stats);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        model.addAttribute("pageTitle", "Discussions");
        return "instructor/discussions";
    }

    @GetMapping("/discussions/{id}")
    @ResponseBody
    public Object getDiscussionById(@PathVariable String id, OAuth2AuthenticationToken auth) {
        try {
            return gatewayService.getDiscussionById(id, Object.class, auth).block();
        } catch (Exception e) {
            return "Failed to load discussion: " + e.getMessage();
        }
    }

    @PostMapping("/discussions")
    @ResponseBody
    public String createDiscussion(@RequestBody Object discussionData, OAuth2AuthenticationToken auth) {
        try {
            gatewayService.createDiscussion(discussionData, Object.class, auth).block();
            return "Discussion created successfully";
        } catch (Exception e) {
            return "Failed to create discussion: " + e.getMessage();
        }
    }

    @PostMapping("/discussions/{id}/comments")
    @ResponseBody
    public String addComment(@PathVariable String id,
                             @RequestBody String comment,
                             OAuth2AuthenticationToken auth) {
        try {
            gatewayService.addComment(id, comment, Object.class, auth).block();
            return "Comment added successfully";
        } catch (Exception e) {
            return "Failed to add comment: " + e.getMessage();
        }
    }

    @GetMapping("/discussions/activity")
    @ResponseBody
    public Object getDiscussionActivity(OAuth2AuthenticationToken auth) {
        try {
            return gatewayService.getDiscussionActivity(Object.class, auth).block();
        } catch (Exception e) {
            return "Failed to load activity: " + e.getMessage();
        }

    }

}