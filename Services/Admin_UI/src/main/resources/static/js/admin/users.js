// /js/admin/users.js

// ==================== STATE MANAGEMENT ====================
let currentPage = 1;
let pageSize = 10;
let totalPages = 1;
let totalElements = 0;
let allUsers = [];
let filteredUsers = [];
let deleteUserId = null;

// ==================== INITIALIZATION ====================
document.addEventListener('DOMContentLoaded', function() {
    console.log('Users.js initialized');

    // Load initial data
    loadUsers(1);
    loadUserStats();

    // Add event listeners for filters
    const searchInput = document.getElementById('user-search');
    const roleFilter = document.getElementById('role-filter');
    const statusFilter = document.getElementById('status-filter');
    const resetBtn = document.getElementById('resetFilters');

    if (searchInput) {
        searchInput.addEventListener('input', debounce(applyFilters, 300));
    }

    if (roleFilter) {
        roleFilter.addEventListener('change', applyFilters);
    }

    if (statusFilter) {
        statusFilter.addEventListener('change', applyFilters);
    }

    if (resetBtn) {
        resetBtn.addEventListener('click', resetFilters);
    }

    // Add event listener for delete modal close button
    const closeBtn = document.querySelector('#deleteModal .close');
    if (closeBtn) {
        closeBtn.addEventListener('click', closeDeleteModal);
    }

    // Close modal when clicking outside
    window.addEventListener('click', function(event) {
        const modal = document.getElementById('deleteModal');
        if (event.target === modal) {
            closeDeleteModal();
        }
    });
});

// ==================== LOADING FUNCTIONS ====================

/**
 * Load users from the API
 * @param {number} page - Page number to load
 */
async function loadUsers(page = 1) {
    try {
        showLoading();

        const params = {
            page: page - 1, // API uses 0-based pagination
            size: pageSize,
            sort: 'createdAt,desc'
        };

        console.log(`Loading users page ${page} with params:`, params);

        const response = await window.apiClient.getUsers(params);
        console.log('Users response:', response);

        // Handle the paginated response from Spring Boot
        if (response && response.content) {
            allUsers = response.content;
            totalPages = response.totalPages || 1;
            totalElements = response.totalElements || 0;
            currentPage = (response.number || 0) + 1;

            console.log(`Loaded ${allUsers.length} users, total: ${totalElements}, pages: ${totalPages}`);
        }
        // Handle array response (non-paginated)
        else if (Array.isArray(response)) {
            allUsers = response;
            totalPages = 1;
            totalElements = response.length;
            currentPage = 1;
            console.log(`Loaded ${allUsers.length} users (non-paginated)`);
        }
        // Handle empty response
        else {
            allUsers = [];
            totalPages = 1;
            totalElements = 0;
            currentPage = 1;
            console.log('No users found');
        }

        // Store filtered users separately for filter functionality
        filteredUsers = [...allUsers];

        renderUsers(allUsers);
        renderPagination();
        updateUserCount();

    } catch (error) {
        console.error('Failed to load users:', error);

        // Don't show error for auth redirects (they handle themselves)
        if (error.message && (
            error.message.includes('Session expired') ||
            error.message.includes('Authentication required')
        )) {
            return;
        }

        showError('Failed to load users: ' + (error.message || 'Unknown error'));
        renderEmptyState();
    } finally {
        hideLoading();
    }
}

/**
 * Load user statistics
 */
async function loadUserStats() {
    try {
        // Try to get real stats first
        let stats;

        // If you have a dedicated stats endpoint, use it
        if (window.apiClient.getUserStats) {
            stats = await window.apiClient.getUserStats();
        } else {
            // Otherwise calculate from current users
            stats = await calculateUserStats();
        }

        console.log('User stats:', stats);

        // Update the UI with stats
        document.getElementById('total-users').textContent = formatNumber(stats?.total || 0);
        document.getElementById('active-users').textContent = formatNumber(stats?.activeToday || 0);
        document.getElementById('new-users').textContent = formatNumber(stats?.newThisMonth || 0);
        document.getElementById('pending-users').textContent = formatNumber(stats?.pending || 0);

    } catch (error) {
        console.warn('Could not load user stats:', error);
        // Set default values
        document.getElementById('total-users').textContent = '0';
        document.getElementById('active-users').textContent = '0';
        document.getElementById('new-users').textContent = '0';
        document.getElementById('pending-users').textContent = '0';
    }
}

/**
 * Calculate user stats from the loaded users
 * This is a fallback if no dedicated stats endpoint exists
 */
async function calculateUserStats() {
    try {
        // Load a reasonable number of users to calculate stats
        const response = await window.apiClient.getUsers({ size: 100 });

        let users = [];
        let total = 0;

        if (response && response.content) {
            users = response.content;
            total = response.totalElements || users.length;
        } else if (Array.isArray(response)) {
            users = response;
            total = response.length;
        }

        // Calculate active users (last 24 hours)
        const oneDayAgo = new Date();
        oneDayAgo.setDate(oneDayAgo.getDate() - 1);

        const activeToday = users.filter(user => {
            const lastLogin = user.lastLogin ? new Date(user.lastLogin) : null;
            return lastLogin && lastLogin > oneDayAgo;
        }).length;

        // Calculate new users this month
        const firstDayOfMonth = new Date();
        firstDayOfMonth.setDate(1);
        firstDayOfMonth.setHours(0, 0, 0, 0);

        const newThisMonth = users.filter(user => {
            const createdAt = user.createdAt ? new Date(user.createdAt) : null;
            return createdAt && createdAt >= firstDayOfMonth;
        }).length;

        // Calculate pending users (not enabled or email not verified)
        const pending = users.filter(user =>
            !user.enabled || !user.emailVerified
        ).length;

        return {
            total: total,
            activeToday: activeToday,
            newThisMonth: newThisMonth,
            pending: pending
        };

    } catch (error) {
        console.warn('Error calculating stats:', error);
        return {
            total: allUsers.length,
            activeToday: 0,
            newThisMonth: 0,
            pending: 0
        };
    }
}

// ==================== RENDERING FUNCTIONS ====================

/**
 * Render users in the table
 * @param {Array} users - Array of user objects to render
 */
function renderUsers(users) {
    const tbody = document.getElementById('users-table');

    if (!tbody) {
        console.error('Users table element not found');
        return;
    }

    if (!users || users.length === 0) {
        renderEmptyState();
        return;
    }

    tbody.innerHTML = users.map(user => {
        const name = user.name || user.username || 'Unknown User';
        const email = user.email || 'No email provided';
        const role = user.role || user.userType || 'STUDENT';
        const status = user.enabled ? 'Active' : 'Inactive';
        const emailVerified = user.emailVerified ? 'Verified' : 'Unverified';
        const createdAt = user.createdAt ? formatDate(user.createdAt) : 'N/A';
        const lastLogin = user.lastLogin ? formatLastActive(user.lastLogin) : 'Never';

        return `
            <tr>
                <td>
                    <div class="user-info">
                        <div class="user-avatar avatar-bg-${getAvatarColor(role)}">
                            ${getInitials(name)}
                        </div>
                        <div class="user-details">
                            <span class="user-name">${escapeHtml(name)}</span>
                            <span class="user-username">@${escapeHtml(user.username || 'unknown')}</span>
                        </div>
                    </div>
                </td>
                <td>
                    <div>${escapeHtml(email)}</div>
                    <small class="text-muted">${emailVerified}</small>
                </td>
                <td>
                    <span class="badge badge-${getRoleBadgeColor(role)}">
                        ${escapeHtml(role)}
                    </span>
                </td>
                <td>
                    <span class="badge badge-${status === 'Active' ? 'success' : 'secondary'}">
                        ${status}
                    </span>
                </td>
                <td>${createdAt}</td>
                <td>
                    <span title="${user.lastLogin ? new Date(user.lastLogin).toLocaleString() : ''}">
                        ${lastLogin}
                    </span>
                </td>
                <td>
                    <div class="action-group">
                        <a href="/admin/users/${user.id}/edit" class="btn-icon edit" title="Edit User">
                            <i class="bi bi-pencil"></i>
                        </a>
                        <button class="btn-icon view" onclick="viewUserDetails('${user.id}')" title="View Details">
                            <i class="bi bi-eye"></i>
                        </button>
                        <button class="btn-icon delete" onclick="showDeleteModal('${user.id}', '${escapeHtml(name)}')" title="Delete User">
                            <i class="bi bi-trash"></i>
                        </button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

/**
 * Render empty state when no users are found
 */
function renderEmptyState() {
    const tbody = document.getElementById('users-table');
    if (!tbody) return;

    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center" style="padding: 60px 20px;">
                <i class="bi bi-people" style="font-size: 64px; color: #d1d5db;"></i>
                <p class="text-muted" style="margin-top: 20px; font-size: 1.1rem;">No users found</p>
                <p class="text-muted" style="font-size: 0.9rem;">Try adjusting your filters or create a new user</p>
                <a href="/admin/users/create" class="btn-add-user" style="display: inline-flex; margin-top: 15px;">
                    <i class="bi bi-plus-circle"></i> Add New User
                </a>
            </td>
        </tr>
    `;
}

/**
 * Show loading state in the table
 */
function showLoading() {
    const tbody = document.getElementById('users-table');
    if (!tbody) return;

    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center" style="padding: 60px 20px;">
                <div class="spinner"></div>
                <p class="text-muted" style="margin-top: 20px;">Loading users...</p>
            </td>
        </tr>
    `;
}

/**
 * Hide loading state (just a placeholder since loading is removed when rendering)
 */
function hideLoading() {
    // Loading is automatically removed when renderUsers is called
}

/**
 * Render pagination controls
 */
function renderPagination() {
    const container = document.getElementById('pagination-container');
    if (!container) return;

    if (totalPages <= 1) {
        container.innerHTML = '';
        return;
    }

    let html = '<ul class="pagination">';

    // Previous button
    html += `
        <li class="page-item ${currentPage === 1 ? 'disabled' : ''}">
            <a class="page-link" href="#" onclick="loadUsers(${currentPage - 1}); return false;" ${currentPage === 1 ? 'tabindex="-1"' : ''}>
                <i class="bi bi-chevron-left"></i> Previous
            </a>
        </li>
    `;

    // Page numbers
    const maxVisiblePages = 5;
    let startPage = Math.max(1, currentPage - Math.floor(maxVisiblePages / 2));
    let endPage = Math.min(totalPages, startPage + maxVisiblePages - 1);

    if (endPage - startPage + 1 < maxVisiblePages) {
        startPage = Math.max(1, endPage - maxVisiblePages + 1);
    }

    // First page
    if (startPage > 1) {
        html += `
            <li class="page-item">
                <a class="page-link" href="#" onclick="loadUsers(1); return false;">1</a>
            </li>
        `;
        if (startPage > 2) {
            html += `<li class="page-item disabled"><span class="page-link">...</span></li>`;
        }
    }

    // Page numbers
    for (let i = startPage; i <= endPage; i++) {
        html += `
            <li class="page-item ${i === currentPage ? 'active' : ''}">
                <a class="page-link" href="#" onclick="loadUsers(${i}); return false;">${i}</a>
            </li>
        `;
    }

    // Last page
    if (endPage < totalPages) {
        if (endPage < totalPages - 1) {
            html += `<li class="page-item disabled"><span class="page-link">...</span></li>`;
        }
        html += `
            <li class="page-item">
                <a class="page-link" href="#" onclick="loadUsers(${totalPages}); return false;">${totalPages}</a>
            </li>
        `;
    }

    // Next button
    html += `
        <li class="page-item ${currentPage === totalPages ? 'disabled' : ''}">
            <a class="page-link" href="#" onclick="loadUsers(${currentPage + 1}); return false;" ${currentPage === totalPages ? 'tabindex="-1"' : ''}>
                Next <i class="bi bi-chevron-right"></i>
            </a>
        </li>
    `;

    html += '</ul>';

    // Add page info
    html += `
        <div class="pagination-info">
            Showing page ${currentPage} of ${totalPages} (${totalElements} total users)
        </div>
    `;

    container.innerHTML = html;
}

// ==================== FILTER FUNCTIONS ====================

/**
 * Apply filters to the user list
 */
function applyFilters() {
    const searchTerm = document.getElementById('user-search')?.value.toLowerCase() || '';
    const roleFilter = document.getElementById('role-filter')?.value || 'all';
    const statusFilter = document.getElementById('status-filter')?.value || 'all';

    console.log('Applying filters:', { searchTerm, roleFilter, statusFilter });

    const filtered = allUsers.filter(user => {
        // Search filter
        const matchesSearch = !searchTerm ||
            (user.name && user.name.toLowerCase().includes(searchTerm)) ||
            (user.email && user.email.toLowerCase().includes(searchTerm)) ||
            (user.username && user.username.toLowerCase().includes(searchTerm));

        // Role filter
        const userRole = (user.role || user.userType || '').toUpperCase();
        const matchesRole = roleFilter === 'all' || userRole === roleFilter;

        // Status filter
        let matchesStatus = statusFilter === 'all';
        if (statusFilter === 'active') {
            matchesStatus = user.enabled === true;
        } else if (statusFilter === 'inactive') {
            matchesStatus = user.enabled === false;
        }

        return matchesSearch && matchesRole && matchesStatus;
    });

    console.log(`Filtered ${filtered.length} users from ${allUsers.length}`);

    filteredUsers = filtered;
    renderUsers(filtered);
    document.getElementById('user-count').textContent = filtered.length;
}

/**
 * Reset all filters to default values
 */
function resetFilters() {
    console.log('Resetting filters');

    const searchInput = document.getElementById('user-search');
    const roleFilter = document.getElementById('role-filter');
    const statusFilter = document.getElementById('status-filter');

    if (searchInput) searchInput.value = '';
    if (roleFilter) roleFilter.value = 'all';
    if (statusFilter) statusFilter.value = 'all';

    filteredUsers = [...allUsers];
    renderUsers(allUsers);
    updateUserCount();
}

/**
 * Update the displayed user count
 */
function updateUserCount() {
    const countEl = document.getElementById('user-count');
    if (countEl) {
        countEl.textContent = filteredUsers.length || allUsers.length || 0;
    }
}

// ==================== DELETE MODAL FUNCTIONS ====================

/**
 * Show the delete confirmation modal
 * @param {string} userId - ID of user to delete
 * @param {string} userName - Name of user to delete
 */
function showDeleteModal(userId, userName) {
    deleteUserId = userId;
    const modal = document.getElementById('deleteModal');
    const userNameSpan = document.getElementById('deleteUserName');

    if (userNameSpan) {
        userNameSpan.textContent = userName;
    }

    if (modal) {
        modal.classList.add('show');
        // Prevent body scrolling
        document.body.style.overflow = 'hidden';
    }
}

/**
 * Close the delete modal
 */
function closeDeleteModal() {
    const modal = document.getElementById('deleteModal');
    if (modal) {
        modal.classList.remove('show');
    }
    deleteUserId = null;
    // Restore body scrolling
    document.body.style.overflow = '';
}

/**
 * Confirm and execute user deletion
 */
async function confirmDelete() {
    if (!deleteUserId) {
        console.error('No user ID to delete');
        return;
    }

    try {
        console.log(`Deleting user: ${deleteUserId}`);

        const result = await window.apiClient.deleteUser(deleteUserId);
        console.log('Delete result:', result);

        closeDeleteModal();
        showSuccess('User deleted successfully');

        // Reload current page
        await loadUsers(currentPage);
        await loadUserStats();

    } catch (error) {
        console.error('Failed to delete user:', error);

        // Don't show error for auth redirects
        if (error.message && (
            error.message.includes('Session expired') ||
            error.message.includes('Authentication required')
        )) {
            return;
        }

        showError('Failed to delete user: ' + (error.message || 'Unknown error'));
        closeDeleteModal();
    }
}

// ==================== UTILITY FUNCTIONS ====================

/**
 * View user details (placeholder - implement as needed)
 * @param {string} userId - ID of user to view
 */
function viewUserDetails(userId) {
    console.log('View user details:', userId);
    // You can implement a modal or redirect to a details page
    window.location.href = `/admin/users/${userId}/edit`;
}

/**
 * Export users data
 */
async function exportUsers() {
    try {
        showSuccess('Preparing export...');

        // You'll need to implement this endpoint
        window.location.href = '/admin/users/export';

    } catch (error) {
        console.error('Export failed:', error);
        showError('Failed to export users: ' + error.message);
    }
}

/**
 * Get initials from a name
 * @param {string} name - Full name
 * @returns {string} Initials (max 2 characters)
 */
function getInitials(name) {
    if (!name) return 'U';

    const words = name.split(' ').filter(word => word.length > 0);

    if (words.length === 0) return 'U';
    if (words.length === 1) return words[0].charAt(0).toUpperCase();

    return (words[0].charAt(0) + words[words.length - 1].charAt(0)).toUpperCase();
}

/**
 * Get avatar color based on role
 * @param {string} role - User role
 * @returns {string} Color class suffix
 */
function getAvatarColor(role) {
    const colors = {
        'ADMIN': 'danger',
        'ROOT_ADMIN': 'danger',
        'INSTRUCTOR': 'success',
        'STUDENT': 'primary',
        'default': 'secondary'
    };
    return colors[role] || colors.default;
}

/**
 * Get badge color based on role
 * @param {string} role - User role
 * @returns {string} Color class suffix
 */
function getRoleBadgeColor(role) {
    const colors = {
        'ADMIN': 'danger',
        'ROOT_ADMIN': 'danger',
        'INSTRUCTOR': 'success',
        'STUDENT': 'primary',
        'default': 'secondary'
    };
    return colors[role] || colors.default;
}

/**
 * Format date to readable string
 * @param {string|Date} date - Date to format
 * @returns {string} Formatted date
 */
function formatDate(date) {
    if (!date) return 'N/A';

    try {
        const d = new Date(date);
        if (isNaN(d.getTime())) return 'Invalid date';

        return d.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    } catch (error) {
        console.warn('Date formatting error:', error);
        return 'Invalid date';
    }
}

/**
 * Format last active time
 * @param {string|Date} date - Last active date
 * @returns {string} Relative time string
 */
function formatLastActive(date) {
    if (!date) return 'Never';

    try {
        const now = new Date();
        const last = new Date(date);

        if (isNaN(last.getTime())) return 'Unknown';

        const diffMs = now - last;
        const diffMins = Math.floor(diffMs / 60000);

        if (diffMins < 1) return 'Just now';
        if (diffMins < 60) return `${diffMins} minute${diffMins === 1 ? '' : 's'} ago`;

        const diffHours = Math.floor(diffMins / 60);
        if (diffHours < 24) return `${diffHours} hour${diffHours === 1 ? '' : 's'} ago`;

        const diffDays = Math.floor(diffHours / 24);
        if (diffDays < 30) return `${diffDays} day${diffDays === 1 ? '' : 's'} ago`;

        const diffMonths = Math.floor(diffDays / 30);
        return `${diffMonths} month${diffMonths === 1 ? '' : 's'} ago`;

    } catch (error) {
        console.warn('Last active formatting error:', error);
        return 'Unknown';
    }
}

/**
 * Format number with commas
 * @param {number} num - Number to format
 * @returns {string} Formatted number
 */
function formatNumber(num) {
    return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
}

/**
 * Escape HTML to prevent XSS
 * @param {string} text - Text to escape
 * @returns {string} Escaped HTML
 */
function escapeHtml(text) {
    if (!text) return '';

    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Debounce function to limit function calls
 * @param {Function} func - Function to debounce
 * @param {number} wait - Wait time in milliseconds
 * @returns {Function} Debounced function
 */
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// ==================== ALERT FUNCTIONS ====================

/**
 * Show error alert
 * @param {string} message - Error message
 */
function showError(message) {
    const alert = document.getElementById('errorAlert');
    const messageEl = document.getElementById('errorMessage');

    if (alert && messageEl) {
        messageEl.textContent = message;
        alert.style.display = 'flex';

        // Auto-hide after 5 seconds
        setTimeout(() => {
            alert.style.display = 'none';
        }, 5000);
    } else {
        console.error('Error:', message);
    }
}

/**
 * Show success alert
 * @param {string} message - Success message
 */
function showSuccess(message) {
    const alert = document.getElementById('successAlert');
    const messageEl = document.getElementById('successMessage');

    if (alert && messageEl) {
        messageEl.textContent = message;
        alert.style.display = 'flex';

        // Auto-hide after 3 seconds
        setTimeout(() => {
            alert.style.display = 'none';
        }, 3000);
    } else {
        console.log('Success:', message);
    }
}

// ==================== EXPORT FUNCTIONS FOR GLOBAL ACCESS ====================

// Make functions globally available for onclick handlers
window.loadUsers = loadUsers;
window.showDeleteModal = showDeleteModal;
window.closeDeleteModal = closeDeleteModal;
window.confirmDelete = confirmDelete;
window.resetFilters = resetFilters;
window.exportUsers = exportUsers;
window.viewUserDetails = viewUserDetails;
window.applyFilters = applyFilters;