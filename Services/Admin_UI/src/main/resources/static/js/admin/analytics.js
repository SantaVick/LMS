// /js/admin/analytics.js

// ==================== STATE MANAGEMENT ====================
let userGrowthChart, userDistributionChart, courseEngagementChart, revenueChart;
let currentPeriod = 'week';
let analyticsData = {};

// ==================== INITIALIZATION ====================
document.addEventListener('DOMContentLoaded', function() {
    // Wait for apiClient to be available
    waitForApiClient()
        .then(() => {
            console.log('API Client ready, initializing analytics...');
            loadAnalyticsData();

            // Check for URL parameters
            const urlParams = new URLSearchParams(window.location.search);
            if (urlParams.has('success')) {
                showSuccess(urlParams.get('success'));
            }
            if (urlParams.has('error')) {
                showError(urlParams.get('error'));
            }
        })
        .catch((error) => {
            console.error('Failed to load apiClient:', error);
            showError('Failed to initialize application. Please refresh the page.');
        });
});

function waitForApiClient(maxAttempts = 10) {
    return new Promise((resolve, reject) => {
        let attempts = 0;

        const checkInterval = setInterval(() => {
            attempts++;

            if (window.apiClient) {
                clearInterval(checkInterval);
                resolve(window.apiClient);
            } else if (attempts >= maxAttempts) {
                clearInterval(checkInterval);
                reject(new Error('apiClient failed to load'));
            }
        }, 100);
    });
}

// ==================== LOADING FUNCTIONS ====================

async function loadAnalyticsData() {
    try {
        showLoading();

        // Calculate date range based on period
        const { startDate, endDate } = getDateRangeFromPeriod(currentPeriod);

        console.log(`Loading analytics for period: ${currentPeriod}`, { startDate, endDate });

        // Fetch all analytics data in parallel
        const [overview, userGrowth, distribution, engagement, revenue, topCourses] = await Promise.all([
            fetchOverview(startDate, endDate),
            fetchUserGrowth(startDate, endDate),
            fetchUserDistribution(),
            fetchCourseEngagement(startDate, endDate),
            fetchRevenue(startDate, endDate),
            fetchTopCourses()
        ]);

        // Store data
        analyticsData = {
            overview,
            userGrowth,
            distribution,
            engagement,
            revenue,
            topCourses
        };

        // Update UI
        updateMetrics(overview);
        renderUserGrowthChart(userGrowth);
        renderUserDistributionChart(distribution);
        renderCourseEngagementChart(engagement);
        renderRevenueChart(revenue);
        renderTopCourses(topCourses);

    } catch (error) {
        console.error('Failed to load analytics:', error);

        if (error.message && (
            error.message.includes('Session expired') ||
            error.message.includes('Authentication required')
        )) {
            return;
        }

        showError('Failed to load analytics data: ' + (error.message || 'Unknown error'));
        renderEmptyState();
    } finally {
        hideLoading();
    }
}

// ==================== API FETCH FUNCTIONS ====================

async function fetchOverview(startDate, endDate) {
    try {
        // Try to get from admin analytics endpoint
        const response = await window.apiClient.request('/api/v1/admin/analytics', {
            method: 'GET',
            params: { startDate, endDate }
        });

        return response || {
            totalUsers: 0,
            userGrowth: 0,
            activeUsers: 0,
            activeGrowth: 0,
            totalCourses: 0,
            courseGrowth: 0,
            completionRate: 0,
            completionGrowth: 0
        };
    } catch (error) {
        console.warn('Could not fetch overview, using mock data:', error);
        // Return mock data for demo
        return getMockOverview();
    }
}

async function fetchUserGrowth(startDate, endDate) {
    try {
        const response = await window.apiClient.request('/api/v1/admin/analytics/user-growth', {
            method: 'GET',
            params: { startDate, endDate }
        });

        return response || getMockUserGrowth();
    } catch (error) {
        console.warn('Could not fetch user growth, using mock data:', error);
        return getMockUserGrowth();
    }
}

async function fetchUserDistribution() {
    try {
        const response = await window.apiClient.request('/api/v1/admin/analytics/user-distribution', {
            method: 'GET'
        });

        return response || getMockUserDistribution();
    } catch (error) {
        console.warn('Could not fetch user distribution, using mock data:', error);
        return getMockUserDistribution();
    }
}

async function fetchCourseEngagement(startDate, endDate) {
    try {
        const response = await window.apiClient.request('/api/v1/admin/analytics/course-engagement', {
            method: 'GET',
            params: { startDate, endDate }
        });

        return response || getMockCourseEngagement();
    } catch (error) {
        console.warn('Could not fetch course engagement, using mock data:', error);
        return getMockCourseEngagement();
    }
}

async function fetchRevenue(startDate, endDate) {
    try {
        const response = await window.apiClient.request('/api/v1/admin/analytics/revenue', {
            method: 'GET',
            params: { startDate, endDate }
        });

        return response || getMockRevenue();
    } catch (error) {
        console.warn('Could not fetch revenue, using mock data:', error);
        return getMockRevenue();
    }
}

async function fetchTopCourses() {
    try {
        const response = await window.apiClient.request('/api/v1/courses/top', {
            method: 'GET',
            params: { limit: 5 }
        });

        return response || getMockTopCourses();
    } catch (error) {
        console.warn('Could not fetch top courses, using mock data:', error);
        return getMockTopCourses();
    }
}

// ==================== MOCK DATA FUNCTIONS (for development) ====================

function getMockOverview() {
    return {
        totalUsers: 1250,
        userGrowth: 12.5,
        activeUsers: 845,
        activeGrowth: 8.3,
        totalCourses: 48,
        courseGrowth: 15.2,
        completionRate: 67,
        completionGrowth: 5.1
    };
}

function getMockUserGrowth() {
    const days = 7;
    const labels = [];
    const newUsers = [];
    const activeUsers = [];

    const today = new Date();
    for (let i = days - 1; i >= 0; i--) {
        const d = new Date(today);
        d.setDate(d.getDate() - i);
        labels.push(d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' }));

        // Generate random data
        newUsers.push(Math.floor(Math.random() * 50) + 20);
        activeUsers.push(Math.floor(Math.random() * 100) + 50);
    }

    return { labels, newUsers, activeUsers };
}

function getMockUserDistribution() {
    return {
        students: 850,
        instructors: 320,
        admins: 80
    };
}

function getMockCourseEngagement() {
    return {
        labels: ['Course 1', 'Course 2', 'Course 3', 'Course 4', 'Course 5'],
        enrollments: [450, 380, 320, 290, 210],
        completions: [320, 280, 210, 190, 140]
    };
}

function getMockRevenue() {
    const days = 7;
    const labels = [];
    const revenue = [];

    const today = new Date();
    for (let i = days - 1; i >= 0; i--) {
        const d = new Date(today);
        d.setDate(d.getDate() - i);
        labels.push(d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' }));

        // Generate random revenue between $1000 and $5000
        revenue.push(Math.floor(Math.random() * 4000) + 1000);
    }

    return { labels, revenue };
}

function getMockTopCourses() {
    return [
        { title: 'Introduction to Web Development', code: 'WEB101', instructor: 'John Smith', enrollments: 450, completionRate: 78, rating: 4.7 },
        { title: 'Advanced JavaScript', code: 'JS201', instructor: 'Jane Doe', enrollments: 380, completionRate: 72, rating: 4.5 },
        { title: 'React Fundamentals', code: 'REACT101', instructor: 'Bob Johnson', enrollments: 320, completionRate: 68, rating: 4.8 },
        { title: 'Python for Beginners', code: 'PY101', instructor: 'Alice Brown', enrollments: 290, completionRate: 82, rating: 4.6 },
        { title: 'Database Design', code: 'DB301', instructor: 'Charlie Wilson', enrollments: 210, completionRate: 64, rating: 4.3 }
    ];
}

// ==================== HELPER FUNCTIONS ====================

function getDateRangeFromPeriod(period) {
    const endDate = new Date();
    let startDate = new Date();

    switch(period) {
        case 'today':
            startDate.setHours(0, 0, 0, 0);
            break;
        case 'week':
            startDate.setDate(startDate.getDate() - 7);
            break;
        case 'month':
            startDate.setMonth(startDate.getMonth() - 1);
            break;
        case 'quarter':
            startDate.setMonth(startDate.getMonth() - 3);
            break;
        case 'year':
            startDate.setFullYear(startDate.getFullYear() - 1);
            break;
        default:
            startDate.setDate(startDate.getDate() - 7);
    }

    return {
        startDate: startDate.toISOString().split('T')[0],
        endDate: endDate.toISOString().split('T')[0]
    };
}

function updateMetrics(data) {
    if (!data) return;

    document.getElementById('totalUsers').textContent = formatNumber(data.totalUsers || 0);
    document.getElementById('userTrend').innerHTML = getTrendHtml(data.userGrowth);

    document.getElementById('activeUsers').textContent = formatNumber(data.activeUsers || 0);
    document.getElementById('activeTrend').innerHTML = getTrendHtml(data.activeGrowth);

    document.getElementById('totalCourses').textContent = formatNumber(data.totalCourses || 0);
    document.getElementById('courseTrend').innerHTML = getTrendHtml(data.courseGrowth);

    document.getElementById('completionRate').textContent = (data.completionRate || 0) + '%';
    document.getElementById('completionTrend').innerHTML = getTrendHtml(data.completionGrowth);
}

function getTrendHtml(growth) {
    if (growth === undefined || growth === null) return '';
    const isPositive = growth >= 0;
    const icon = isPositive ? 'bi-arrow-up' : 'bi-arrow-down';
    const colorClass = isPositive ? 'trend-up' : 'trend-down';

    return `
        <i class="bi ${icon} ${colorClass}"></i>
        ${Math.abs(growth)}% from last period
    `;
}

// ==================== CHART RENDERING ====================

function renderUserGrowthChart(data) {
    const ctx = document.getElementById('userGrowthChart')?.getContext('2d');
    if (!ctx) return;

    if (userGrowthChart) userGrowthChart.destroy();

    const labels = data?.labels || getDefaultLabels(7);
    const newUsers = data?.newUsers || generateRandomData(7, 20, 70);
    const activeUsers = data?.activeUsers || generateRandomData(7, 50, 150);

    userGrowthChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'New Users',
                    data: newUsers,
                    borderColor: '#667eea',
                    backgroundColor: 'rgba(102, 126, 234, 0.1)',
                    borderWidth: 2,
                    tension: 0.4,
                    fill: true
                },
                {
                    label: 'Active Users',
                    data: activeUsers,
                    borderColor: '#28a745',
                    backgroundColor: 'rgba(40, 167, 69, 0.1)',
                    borderWidth: 2,
                    tension: 0.4,
                    fill: true
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'bottom'
                },
                tooltip: {
                    mode: 'index',
                    intersect: false
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    grid: {
                        display: true,
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                x: {
                    grid: {
                        display: false
                    }
                }
            }
        }
    });
}

function renderUserDistributionChart(data) {
    const ctx = document.getElementById('userDistributionChart')?.getContext('2d');
    if (!ctx) return;

    if (userDistributionChart) userDistributionChart.destroy();

    const students = data?.students || 850;
    const instructors = data?.instructors || 320;
    const admins = data?.admins || 80;

    userDistributionChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['Students', 'Instructors', 'Admins'],
            datasets: [{
                data: [students, instructors, admins],
                backgroundColor: ['#667eea', '#28a745', '#dc3545'],
                borderWidth: 0,
                hoverOffset: 4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: {
                        usePointStyle: true,
                        padding: 20
                    }
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const label = context.label || '';
                            const value = context.raw || 0;
                            const total = context.dataset.data.reduce((a, b) => a + b, 0);
                            const percentage = ((value / total) * 100).toFixed(1);
                            return `${label}: ${formatNumber(value)} (${percentage}%)`;
                        }
                    }
                }
            },
            cutout: '60%'
        }
    });
}

function renderCourseEngagementChart(data) {
    const ctx = document.getElementById('courseEngagementChart')?.getContext('2d');
    if (!ctx) return;

    if (courseEngagementChart) courseEngagementChart.destroy();

    const labels = data?.labels || ['Course 1', 'Course 2', 'Course 3', 'Course 4', 'Course 5'];
    const enrollments = data?.enrollments || generateRandomData(5, 200, 500);
    const completions = data?.completions || generateRandomData(5, 100, 400);

    courseEngagementChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Enrollments',
                    data: enrollments,
                    backgroundColor: '#667eea',
                    borderRadius: 4
                },
                {
                    label: 'Completions',
                    data: completions,
                    backgroundColor: '#28a745',
                    borderRadius: 4
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'bottom'
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    grid: {
                        display: true,
                        color: 'rgba(0, 0, 0, 0.05)'
                    }
                },
                x: {
                    grid: {
                        display: false
                    }
                }
            }
        }
    });
}

function renderRevenueChart(data) {
    const ctx = document.getElementById('revenueChart')?.getContext('2d');
    if (!ctx) return;

    if (revenueChart) revenueChart.destroy();

    const labels = data?.labels || getDefaultLabels(7);
    const revenue = data?.revenue || generateRandomData(7, 1000, 5000);

    revenueChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Revenue',
                data: revenue,
                borderColor: '#ffc107',
                backgroundColor: 'rgba(255, 193, 7, 0.1)',
                borderWidth: 3,
                tension: 0.4,
                fill: true
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    display: true,
                    position: 'bottom'
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            let label = context.dataset.label || '';
                            if (label) label += ': ';
                            if (context.parsed.y !== null) {
                                label += '$' + formatNumber(context.parsed.y);
                            }
                            return label;
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    grid: {
                        display: true,
                        color: 'rgba(0, 0, 0, 0.05)'
                    },
                    ticks: {
                        callback: function(value) {
                            return '$' + formatNumber(value);
                        }
                    }
                },
                x: {
                    grid: {
                        display: false
                    }
                }
            }
        }
    });
}

function renderTopCourses(courses) {
    const tbody = document.getElementById('topCoursesTable');
    if (!tbody) return;

    if (!courses || courses.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted">No course data available</td></tr>';
        return;
    }

    tbody.innerHTML = courses.map(course => `
        <tr>
            <td>
                <strong>${escapeHtml(course.title || 'Untitled Course')}</strong>
                <br>
                <small class="text-muted">${escapeHtml(course.code || '')}</small>
            </td>
            <td>${escapeHtml(course.instructor || 'N/A')}</td>
            <td>${formatNumber(course.enrollments || 0)}</td>
            <td>
                <div style="display: flex; align-items: center; gap: 10px;">
                    <div class="progress">
                        <div class="progress-bar" style="width: ${course.completionRate || 0}%"></div>
                    </div>
                    <span>${course.completionRate || 0}%</span>
                </div>
            </td>
            <td>
                <span class="rating-stars">${renderStars(course.rating || 0)}</span>
                ${(course.rating || 0).toFixed(1)}
            </td>
        </tr>
    `).join('');
}

// ==================== UTILITY FUNCTIONS ====================

function renderStars(rating) {
    const fullStars = Math.floor(rating);
    const halfStar = rating % 1 >= 0.5;
    let stars = '';

    for (let i = 0; i < fullStars; i++) stars += '★';
    if (halfStar) stars += '½';
    for (let i = stars.length; i < 5; i++) stars += '☆';

    return stars;
}

function getDefaultLabels(count) {
    const labels = [];
    const today = new Date();
    for (let i = count - 1; i >= 0; i--) {
        const d = new Date(today);
        d.setDate(d.getDate() - i);
        labels.push(d.toLocaleDateString('en-US', { month: 'short', day: 'numeric' }));
    }
    return labels;
}

function generateRandomData(count, min, max) {
    return Array.from({ length: count }, () => Math.floor(Math.random() * (max - min + 1)) + min);
}

function formatNumber(num) {
    if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// ==================== UI STATE FUNCTIONS ====================

function showLoading() {
    // Charts will show loading state through their empty data
    const topCoursesTbody = document.getElementById('topCoursesTable');
    if (topCoursesTbody) {
        topCoursesTbody.innerHTML = `
            <tr>
                <td colspan="5" class="text-center" style="padding: 30px;">
                    <div class="spinner"></div>
                    <p class="text-muted mt-3">Loading courses...</p>
                </td>
            </tr>
        `;
    }
}

function hideLoading() {
    // Loading is removed when data is rendered
}

function renderEmptyState() {
    const topCoursesTbody = document.getElementById('topCoursesTable');
    if (topCoursesTbody) {
        topCoursesTbody.innerHTML = `
            <tr>
                <td colspan="5" class="text-center" style="padding: 30px;">
                    <i class="bi bi-graph-up" style="font-size: 48px; color: #6c757d;"></i>
                    <p class="text-muted mt-3">No analytics data available</p>
                </td>
            </tr>
        `;
    }
}

// ==================== PERIOD CHANGE FUNCTIONS ====================

function changePeriod(period, event) {
    if (event) {
        document.querySelectorAll('.period-btn').forEach(btn => btn.classList.remove('active'));
        event.target.classList.add('active');
    }
    currentPeriod = period;
    loadAnalyticsData();
}

function refreshAnalytics() {
    loadAnalyticsData();
    showSuccess('Analytics refreshed');
}

// ==================== ALERT FUNCTIONS ====================

function showError(message) {
    const alert = document.getElementById('errorAlert');
    const messageEl = document.getElementById('errorMessage');

    if (alert && messageEl) {
        messageEl.textContent = message;
        alert.style.display = 'block';

        setTimeout(() => {
            alert.style.display = 'none';
        }, 5000);
    } else {
        console.error('Error:', message);
    }
}

function showSuccess(message) {
    const alert = document.getElementById('successAlert');
    const messageEl = document.getElementById('successMessage');

    if (alert && messageEl) {
        messageEl.textContent = message;
        alert.style.display = 'block';

        setTimeout(() => {
            alert.style.display = 'none';
        }, 3000);
    } else {
        console.log('Success:', message);
    }
}

// ==================== EXPORT FUNCTIONS FOR GLOBAL ACCESS ====================

// Make functions globally available for onclick handlers
window.changePeriod = changePeriod;
window.refreshAnalytics = refreshAnalytics;
window.loadAnalyticsData = loadAnalyticsData;
window.showError = showError;
window.showSuccess = showSuccess;