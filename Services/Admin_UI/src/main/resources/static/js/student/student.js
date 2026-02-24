// student-api.js - Pure API client for sending requests to backend
// NO authentication logic, NO redirects - ONLY request forwarding

const StudentAPI = (function() {
    // Base URL for your backend API gateway
    const BASE_URL = 'http://localhost:8222';

    // Get CSRF token from meta tags (if available)
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

    // Helper to build headers
    function getHeaders() {
        const headers = {
            'Content-Type': 'application/json'
        };

        // Add CSRF token if present (for POST/PUT/DELETE requests)
        if (csrfToken && csrfHeader) {
            headers[csrfHeader] = csrfToken;
        }

        return headers;
    }

    // Core request function - ONLY sends requests and returns raw response
    async function request(endpoint, method = 'GET', data = null) {
        const url = `${BASE_URL}${endpoint}`;

        const options = {
            method: method,
            headers: getHeaders(),
            credentials: 'include' // Include cookies for session
        };

        if (data && (method === 'POST' || method === 'PUT')) {
            options.body = JSON.stringify(data);
        }

        // Just send the request and return the response
        // Let the calling code handle the response/errors
        return await fetch(url, options);
    }

    // Public API - pure request methods that return promises
    return {
        // GET requests
        get: (endpoint) => request(endpoint, 'GET'),

        // POST requests with data
        post: (endpoint, data) => request(endpoint, 'POST', data),

        // PUT requests with data
        put: (endpoint, data) => request(endpoint, 'PUT', data),

        // DELETE requests
        delete: (endpoint) => request(endpoint, 'DELETE'),

        // ========== Convenience methods for common endpoints ==========

        // Dashboard
        getDashboardStats: () => request('/student/api/dashboard/stats', 'GET'),

        // Courses
        getMyCourses: (page = 0, size = 10) =>
            request(`/student/api/courses?page=${page}&size=${size}`, 'GET'),

        getCourseById: (courseId) =>
            request(`/student/api/courses/${courseId}`, 'GET'),

        getCourseContent: (courseId) =>
            request(`/student/api/courses/${courseId}/content`, 'GET'),

        enrollInCourse: (courseId) =>
            request(`/student/api/courses/${courseId}/enroll`, 'POST'),

        // Enrollments
        getEnrollments: (status = 'all', page = 0, size = 10) =>
            request(`/student/api/enrollments?status=${status}&page=${page}&size=${size}`, 'GET'),

        dropEnrollment: (enrollmentId) =>
            request(`/student/api/enrollments/${enrollmentId}/drop`, 'POST'),

        // Assessments
        getAssessments: (courseId = null, page = 0, size = 10) => {
            let url = `/student/api/assessments?page=${page}&size=${size}`;
            if (courseId) url += `&courseId=${courseId}`;
            return request(url, 'GET');
        },

        getAssessmentById: (assessmentId) =>
            request(`/student/api/assessments/${assessmentId}`, 'GET'),

        submitAssessment: (assessmentId, submission) =>
            request(`/student/api/assessments/${assessmentId}/submit`, 'POST', submission),

        // Discussions
        getDiscussions: (courseId = null, page = 0, size = 10) => {
            let url = `/student/api/discussions?page=${page}&size=${size}`;
            if (courseId) url += `&courseId=${courseId}`;
            return request(url, 'GET');
        },

        getDiscussionById: (discussionId) =>
            request(`/student/api/discussions/${discussionId}`, 'GET'),

        createDiscussion: (discussionData) =>
            request('/student/api/discussions', 'POST', discussionData),

        addComment: (discussionId, content) =>
            request(`/student/api/discussions/${discussionId}/comments`, 'POST', { content }),

        // Notifications
        getNotifications: (unreadOnly = false, page = 0, size = 20) =>
            request(`/student/api/notifications?unreadOnly=${unreadOnly}&page=${page}&size=${size}`, 'GET'),

        markNotificationAsRead: (notificationId) =>
            request(`/student/api/notifications/${notificationId}/read`, 'PUT'),

        markAllNotificationsAsRead: () =>
            request('/student/api/notifications/read-all', 'PUT'),

        // Profile
        getProfile: () => request('/student/api/profile', 'GET'),

        updateProfile: (profileData) => request('/student/api/profile', 'PUT', profileData),

        // User info
        getUserInfo: () => request('/student/api/user/info', 'GET'),

        // Analytics
        getAnalytics: (type, period = 'month') =>
            request(`/student/api/analytics/${type}?period=${period}`, 'GET'),

        // Progress
        getOverallProgress: () => request('/student/api/progress', 'GET'),

        // Search
        search: (query, type = 'all') =>
            request(`/student/api/search?query=${encodeURIComponent(query)}&type=${type}`, 'GET')
    };
})();

// Make it globally available
window.StudentAPI = StudentAPI;