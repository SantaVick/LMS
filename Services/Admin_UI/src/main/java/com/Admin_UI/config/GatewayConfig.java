package com.Admin_UI.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@Configuration
@ConfigurationProperties(prefix = "api.gateway")
public class GatewayConfig {

    private String url;
    private Endpoints endpoints = new Endpoints();

    // Getters and setters
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public Endpoints getEndpoints() { return endpoints; }
    public void setEndpoints(Endpoints endpoints) { this.endpoints = endpoints; }

    public static class Endpoints {
        private String analytics = "/analytics";
        private String assessments = "/api/assessments";
        private String courses = "/api/courses";
        private String forums = "/api/forums";
        private String users = "/api/v1/users";
        private String notifications = "/api/v1/notifications";
        private String auth = "/auth";

        public String getAnalytics() { return analytics; }
        public void setAnalytics(String analytics) { this.analytics = analytics; }

        public String getAssessments() { return assessments; }
        public void setAssessments(String assessments) { this.assessments = assessments; }

        public String getCourses() { return courses; }
        public void setCourses(String courses) { this.courses = courses; }

        public String getForums() { return forums; }
        public void setForums(String forums) { this.forums = forums; }

        public String getUsers() { return users; }
        public void setUsers(String users) { this.users = users; }

        public String getNotifications() { return notifications; }
        public void setNotifications(String notifications) { this.notifications = notifications; }

        public String getAuth() { return auth; }
        public void setAuth(String auth) { this.auth = auth; }
    }

    // Helper methods to build full URLs
    public String getAnalyticsEndpoint() {
        return url + endpoints.getAnalytics();
    }

    public String getAssessmentsEndpoint() {
        return url + endpoints.getAssessments();
    }

    public String getAssessmentByIdEndpoint(String assessmentId) {
        return url + endpoints.getAssessments() + "/" + assessmentId;
    }

    public String getCoursesEndpoint() {
        return url + endpoints.getCourses();
    }

    public String getCourseByIdEndpoint(String courseId) {
        return url + endpoints.getCourses() + "/" + courseId;
    }

    public String getForumsEndpoint() {
        return url + endpoints.getForums();
    }

    public String getForumByIdEndpoint(String forumId) {
        return url + endpoints.getForums() + "/" + forumId;
    }

    public String getUsersEndpoint() {
        return url + endpoints.getUsers();
    }

    public String getUserByIdEndpoint(String userId) {
        return url + endpoints.getUsers() + "/" + userId;
    }

    public String getNotificationsEndpoint() {
        return url + endpoints.getNotifications();
    }

    public String getNotificationByIdEndpoint(String notificationId) {
        return url + endpoints.getNotifications() + "/" + notificationId;
    }

    public String getAuthEndpoint() {
        return url + endpoints.getAuth();
    }

    @Bean(name = "gatewayWebClient")
    public WebClient gatewayWebClient() {
        return WebClient.builder()
                .baseUrl(url)
                .build();
    }
}