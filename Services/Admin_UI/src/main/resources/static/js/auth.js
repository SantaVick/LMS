// /js/auth.js

class AuthService {
    constructor() {
        this.apiClient = window.apiClient;
    }

    async login(username, password) {
        try {
            // Your login endpoint - adjust based on your auth server
            const response = await fetch('/api/v1/auth/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ username, password })
            });

            if (!response.ok) {
                throw new Error('Login failed');
            }

            const data = await response.json();

            // Store token and user info
            // Adjust based on your actual response structure
            const token = data.token || data.accessToken;
            const userId = data.userId || data.user?.id;

            if (token) {
                window.apiClient.setAuthToken(token, userId);
                return { success: true, data: data };
            } else {
                throw new Error('No token received');
            }

        } catch (error) {
            console.error('Login error:', error);
            return { success: false, error: error.message };
        }
    }

    logout() {
        window.apiClient.clearAuth();
        window.location.href = '/login';
    }
}

// Create global instance
window.authService = new AuthService();