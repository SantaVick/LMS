// /js/apiClient.js
class ApiClient {
    constructor() {
        this.baseUrl = 'http://localhost:8222';
        this.csrfToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
        this.csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');

        this.accessToken = null;
        this.tokenType = 'Bearer';

        console.log('ApiClient initialized');
    }

    async fetchToken() {
        try {
            const response = await fetch('/api/auth/token', {
                method: 'GET',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });
            if (!response.ok) throw new Error('Failed to fetch token');

            const data = await response.json();
            this.accessToken = data.access_token;
            this.tokenType = data.token_type || 'Bearer';

            console.log('Token fetched successfully');
            return this.accessToken;
        } catch (error) {
            console.error('Error fetching token:', error);
            window.location.href = '/auth/login?error=session_expired';
            throw error;
        }
    }

    async ensureToken() {
        if (!this.accessToken) {
            await this.fetchToken();
        }
        return this.accessToken;
    }

    async request(endpoint, options = {}) {
        await this.ensureToken();
        const url = endpoint.startsWith('http') ? endpoint : this.baseUrl + endpoint;

        const defaultHeaders = {
            'Accept': 'application/json',
            'Authorization': `${this.tokenType} ${this.accessToken}`
        };

        if (!(options.body instanceof FormData)) {
            defaultHeaders['Content-Type'] = 'application/json';
        }

        if (['POST','PUT','DELETE','PATCH'].includes(options.method) && this.csrfToken && this.csrfHeader) {
            defaultHeaders[this.csrfHeader] = this.csrfToken;
        }

        const config = {
            ...options,
            headers: { ...defaultHeaders, ...options.headers },
            credentials: 'include'
        };

        try {
            const response = await fetch(url, config);
            const contentType = response.headers.get('content-type');

            // Handle 401
            if (response.status === 401) {
                this.accessToken = null;
                await this.fetchToken();
                return this.request(endpoint, options);
            }

            // Handle 403
            if (response.status === 403) {
                let msg = 'Access denied';
                if (contentType && contentType.includes('application/json')) {
                    const data = await response.json().catch(() => null);
                    msg = data?.message || msg;
                }
                throw new Error(msg);
            }

            if (!response.ok) {
                let msg = `HTTP error ${response.status}`;
                if (contentType && contentType.includes('application/json')) {
                    const data = await response.json().catch(() => null);
                    msg = data?.message || msg;
                } else {
                    const text = await response.text().catch(() => null);
                    if (text) msg = text;
                }
                throw new Error(msg);
            }

            if (contentType && contentType.includes('application/json')) {
                const data = await response.json();
                return data.data || data;
            } else {
                return await response.text();
            }
        } catch (error) {
            console.error('API request failed:', error);
            throw error;
        }
    }

    // ================= USERS =================
    async getUsers(params = {}) {
        const qs = new URLSearchParams(params).toString();
        return this.request(`/api/v1/users${qs ? '?' + qs : ''}`);
    }

    async getUserById(userId) {
        return this.request(`/api/v1/users/${userId}`);
    }

    async createUser(userData) {
        return this.request('/api/v1/users', { method: 'POST', body: JSON.stringify(userData) });
    }

    async updateUser(userId, userData) {
        return this.request(`/api/v1/users/${userId}`, { method: 'PUT', body: JSON.stringify(userData) });
    }

    async deleteUser(userId) {
        return this.request(`/api/v1/users/${userId}`, { method: 'DELETE' });
    }

    async getCurrentUser() {
        return this.request('/api/v1/users/me');
    }

    // ================= ROLES =================
    async getRoles(params = {}) {
        const qs = new URLSearchParams(params).toString();
        return this.request(`/api/v1/roles${qs ? '?' + qs : ''}`);
    }

    async getRoleById(roleId) {
        return this.request(`/api/v1/roles/${roleId}`);
    }

    async createRole(roleData) {
        return this.request('/api/v1/roles', { method: 'POST', body: JSON.stringify(roleData) });
    }

    async updateRole(roleId, roleData) {
        return this.request(`/api/v1/roles/${roleId}`, { method: 'PUT', body: JSON.stringify(roleData) });
    }

    async deleteRole(roleId) {
        return this.request(`/api/v1/roles/${roleId}`, { method: 'DELETE' });
    }

    async getRoleStats() {
        return this.request('/api/v1/roles/stats');
    }
    // ================= ENROLLMENTS =================
    async getEnrollments(params = {}) {
        const qs = new URLSearchParams(params).toString();
        return this.request(`/api/v1/enrollments${qs ? '?' + qs : ''}`);
    }

    // ================= ASSESSMENTS =================
    async getAssessments(params = {}) {
        const qs = new URLSearchParams(params).toString();
        return this.request(`/api/v1/assessments${qs ? '?' + qs : ''}`);
    }

    async getAssessmentStats() {
        return this.request(`/api/v1/assessments/stats`);
    }

    // ================= COURSES =================
    async getStudentCourses() {
        return this.request(`/api/v1/courses/student`);
    }

    // ================= NOTIFICATIONS =================
    async getNotifications() {
        return this.request(`/api/v1/notifications`);
    }

    async markNotificationAsRead(id) {
        return this.request(`/api/v1/notifications/${id}/read`, {
            method: 'PUT'
        });
    }

    async markAllNotificationsAsRead() {
        return this.request(`/api/v1/notifications/read-all`, {
            method: 'PUT'
        });
    }

    // ================= PERMISSIONS =================
    async getPermissions() {
        return this.request('/api/v1/permissions');
    }

}

// Create global instance
window.apiClient = new ApiClient();

document.addEventListener('DOMContentLoaded', async function() {
    try {
        await window.apiClient.fetchToken();
        console.log('User authenticated successfully');
    } catch (error) {
        if (!window.location.pathname.includes('/login') && !window.location.pathname.includes('/auth/')) {
            window.location.href = '/auth/login';
        }
    }
});