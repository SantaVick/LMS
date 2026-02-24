package com.Admin_UI.controller;

import com.Admin_UI.service.GatewayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/frontend")
public class FrontendApiController {

    @Autowired
    private GatewayService gatewayService;

    // ===== COURSE ENDPOINTS =====

    @GetMapping("/courses")
    public Mono<?> getAllCourses(OAuth2AuthenticationToken authentication) {
        return gatewayService.getAllCourses(Object.class, authentication);
    }

    @GetMapping("/courses/{id}")
    public Mono<?> getCourseById(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        return gatewayService.getCourseById(id, Object.class, authentication);
    }

    @PostMapping("/courses")
    public Mono<?> createCourse(@RequestBody Object courseData, OAuth2AuthenticationToken authentication) {
        return gatewayService.createCourse(courseData, Object.class, authentication);
    }

    @PutMapping("/courses/{id}")
    public Mono<?> updateCourse(@PathVariable String id, @RequestBody Object courseData, OAuth2AuthenticationToken authentication) {
        return gatewayService.updateCourse(id, courseData, Object.class, authentication);
    }

    @DeleteMapping("/courses/{id}")
    public Mono<Void> deleteCourse(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        return gatewayService.deleteCourse(id, authentication);
    }

    // ===== USER ENDPOINTS =====

    @GetMapping("/users")
    public Mono<?> getAllUsers(OAuth2AuthenticationToken authentication) {
        return gatewayService.getAllUsers(Object.class, authentication);
    }

    @GetMapping("/users/{id}")
    public Mono<?> getUserById(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        return gatewayService.getUserById(id, Object.class, authentication);
    }

    @PostMapping("/users")
    public Mono<?> createUser(@RequestBody Object userData, OAuth2AuthenticationToken authentication) {
        return gatewayService.createUser(userData, Object.class, authentication);
    }

    @PutMapping("/users/{id}")
    public Mono<?> updateUser(@PathVariable String id, @RequestBody Object userData, OAuth2AuthenticationToken authentication) {
        return gatewayService.updateUser(id, userData, Object.class, authentication);
    }

    @DeleteMapping("/users/{id}")
    public Mono<Void> deleteUser(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        return gatewayService.deleteUser(id, authentication);
    }

    // ===== FORUM/DISCUSSION ENDPOINTS =====
/*
    @GetMapping("/forums")
    public Mono<?> getAllForums(OAuth2AuthenticationToken authentication) {
        return gatewayService.getAllForums(Object.class, authentication);
    }

    @GetMapping("/forums/{id}")
    public Mono<?> getForumById(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        return gatewayService.getForumById(id, Object.class, authentication);
    }

    @PostMapping("/forums")
    public Mono<?> createForum(@RequestBody Object forumData, OAuth2AuthenticationToken authentication) {
        return gatewayService.createForum(forumData, Object.class, authentication);
    }

    @GetMapping("/forums/{forumId}/discussions")
    public Mono<?> getDiscussionsByForum(@PathVariable String forumId, OAuth2AuthenticationToken authentication) {
        return gatewayService.getDiscussionsByForum(forumId, Object.class, authentication);
    }

    @PostMapping("/forums/{forumId}/discussions")
    public Mono<?> createDiscussion(@PathVariable String forumId, @RequestBody Object discussionData, OAuth2AuthenticationToken authentication) {
        return gatewayService.createDiscussion(forumId, discussionData, Object.class, authentication);
    }*/

    // ===== NOTIFICATION ENDPOINTS =====

    @GetMapping("/notifications")
    public Mono<?> getUserNotifications(OAuth2AuthenticationToken authentication) {
        return gatewayService.getUserNotifications(Object.class, authentication);
    }

    @PutMapping("/notifications/{id}/read")
    public Mono<?> markNotificationAsRead(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        return gatewayService.markNotificationAsRead(id, Object.class, authentication);
    }

    @PutMapping("/notifications/read-all")
    public Mono<Void> markAllNotificationsAsRead(OAuth2AuthenticationToken authentication) {
        return gatewayService.markAllNotificationsAsRead(authentication);
    }

    @GetMapping("/notifications/unread/count")
    public Mono<?> getUnreadNotificationCount(OAuth2AuthenticationToken authentication) {
        return gatewayService.getUnreadNotificationCount(Object.class, authentication);
    }

    // ===== ENROLLMENT ENDPOINTS =====


    // ===== ASSESSMENT ENDPOINTS =====



    @GetMapping("/assessments/{id}")
    public Mono<?> getAssessmentById(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        return gatewayService.getAssessmentById(id, Object.class, authentication);
    }

    @PostMapping("/assessments/{id}/submit")
    public Mono<?> submitAssessment(@PathVariable String id, @RequestBody Object submissionData, OAuth2AuthenticationToken authentication) {
        return gatewayService.submitAssessment(id, submissionData, Object.class, authentication);
    }

    @GetMapping("/assessments/{id}/submissions")
    public Mono<?> getAssessmentSubmissions(@PathVariable String id, OAuth2AuthenticationToken authentication) {
        return gatewayService.getAssessmentSubmissions(id, Object.class, authentication);
    }



    // ===== AUTHENTICATION ENDPOINTS (PUBLIC) =====

    @PostMapping("/register")
    public Mono<?> registerUser(@RequestBody Map<String, String> userData) {
        return gatewayService.registerUser(userData, Object.class);
    }

    @PostMapping("/email-capture")
    public Mono<?> captureEmail(@RequestBody Map<String, String> emailData) {
        return gatewayService.registerUser(emailData, Object.class);
    }
}