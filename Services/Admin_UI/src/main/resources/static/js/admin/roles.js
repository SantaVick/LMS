// /js/admin/roles.js

// ==================== STATE MANAGEMENT ====================
let allRoles = [];
let allPermissions = [];
let currentRoleId = null;
let deleteRoleId = null;

// ==================== INITIALIZATION ====================
document.addEventListener('DOMContentLoaded', function() {
    // Wait for apiClient to be available
    waitForApiClient()
        .then(() => {
            console.log('API Client ready, initializing role management...');
            loadRoles();
            loadPermissions();
            loadRoleStats();

            // Check for URL parameters
            const urlParams = new URLSearchParams(window.location.search);
            if (urlParams.has('success')) {
                showSuccess(urlParams.get('success'));
            }
            if (urlParams.has('error')) {
                showError(urlParams.get('error'));
            }

            // Close modal when clicking outside
            window.addEventListener('click', function(event) {
                const roleModal = document.getElementById('roleModal');
                const deleteModal = document.getElementById('deleteModal');

                if (event.target === roleModal) {
                    closeRoleModal();
                }
                if (event.target === deleteModal) {
                    closeDeleteModal();
                }
            });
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

async function loadRoles() {
    try {
        showLoading();

        const roles = await window.apiClient.getRoles({ size: 100 });
        console.log('Roles loaded:', roles);

        // Handle both paginated and non-paginated responses
        if (roles && roles.content) {
            allRoles = roles.content;
        } else if (Array.isArray(roles)) {
            allRoles = roles;
        } else {
            allRoles = [];
        }

        renderRoles(allRoles);

    } catch (error) {
        console.error('Failed to load roles:', error);

        if (error.message && (
            error.message.includes('Session expired') ||
            error.message.includes('Authentication required')
        )) {
            return;
        }

        showError('Failed to load roles: ' + (error.message || 'Unknown error'));
        renderEmptyState();
    } finally {
        hideLoading();
    }
}

async function loadPermissions() {
    try {
        const permissions = await window.apiClient.getPermissions();
        console.log('Permissions loaded:', permissions);

        if (Array.isArray(permissions)) {
            allPermissions = permissions;
        } else if (permissions && permissions.content) {
            allPermissions = permissions.content;
        } else {
            allPermissions = [];
        }

    } catch (error) {
        console.error('Failed to load permissions:', error);
        // Don't show error for permissions - just use empty array
        allPermissions = [];
    }
}

async function loadRoleStats() {
    try {
        const stats = await window.apiClient.getRoleStats();
        console.log('Role stats:', stats);

        if (stats) {
            document.getElementById('totalRoles').textContent = stats.totalRoles || allRoles.length || '0';
            document.getElementById('systemRoles').textContent = stats.systemRoles || calculateSystemRoles() || '0';
            document.getElementById('customRoles').textContent = stats.customRoles || calculateCustomRoles() || '0';
            document.getElementById('totalPermissions').textContent = stats.totalPermissions || allPermissions.length || '0';
        }
    } catch (error) {
        console.warn('Could not load role stats:', error);
        // Calculate from loaded data
        document.getElementById('totalRoles').textContent = allRoles.length || '0';
        document.getElementById('systemRoles').textContent = calculateSystemRoles();
        document.getElementById('customRoles').textContent = calculateCustomRoles();
        document.getElementById('totalPermissions').textContent = allPermissions.length || '0';
    }
}

function calculateSystemRoles() {
    const systemRoles = allRoles.filter(role =>
        role.system === true ||
        ['ADMIN', 'INSTRUCTOR', 'STUDENT'].includes(role.name)
    );
    return systemRoles.length;
}

function calculateCustomRoles() {
    const customRoles = allRoles.filter(role =>
        role.system !== true &&
        !['ADMIN', 'INSTRUCTOR', 'STUDENT'].includes(role.name)
    );
    return customRoles.length;
}

// ==================== RENDERING FUNCTIONS ====================

function renderRoles(roles) {
    const grid = document.getElementById('rolesGrid');

    if (!grid) return;

    if (!roles || roles.length === 0) {
        renderEmptyState();
        return;
    }

    grid.innerHTML = roles.map(role => `
        <div class="role-card">
            <div class="role-icon" style="background: ${getRoleColor(role.name)}20; color: ${getRoleColor(role.name)}">
                <i class="bi ${getRoleIcon(role.name)}"></i>
            </div>
            <h5>${escapeHtml(role.name)}</h5>
            <p class="text-muted" style="font-size: 0.9rem;">${escapeHtml(role.description || 'No description')}</p>

            <div class="role-stats">
                <div>
                    <small class="text-muted d-block">Users</small>
                    <strong>${role.userCount || role.users?.length || 0}</strong>
                </div>
                <div>
                    <small class="text-muted d-block">Permissions</small>
                    <strong>${role.permissionCount || role.permissions?.length || 0}</strong>
                </div>
            </div>

            <div style="margin-bottom: 15px; min-height: 24px;">
                ${renderPermissionTags(role.permissions || [])}
            </div>

            <div style="display: flex; gap: 10px;">
                <button class="btn-primary" style="flex: 1;" onclick="editRole('${role.id}')">
                    <i class="bi bi-pencil"></i> Edit
                </button>
                ${!role.system && !isSystemRole(role.name) ? `
                    <button class="btn-danger" style="flex: 1;" onclick="showDeleteModal('${role.id}', '${escapeHtml(role.name)}')">
                        <i class="bi bi-trash"></i> Delete
                    </button>
                ` : `
                    <span class="btn-cancel" style="flex: 1; text-align: center; background: #e9ecef; cursor: default;">
                        <i class="bi bi-shield-check"></i> System
                    </span>
                `}
            </div>
        </div>
    `).join('');
}

function renderPermissionTags(permissions) {
    if (!permissions || permissions.length === 0) {
        return '<span class="text-muted" style="font-size: 0.85rem;">No permissions</span>';
    }

    const permissionNames = permissions.map(p =>
        typeof p === 'string' ? p : (p.name || p)
    );

    return permissionNames.slice(0, 3).map(name =>
        `<span class="permission-tag">${escapeHtml(name)}</span>`
    ).join('') + (permissionNames.length > 3 ?
        `<span class="permission-tag">+${permissionNames.length - 3} more</span>` : '');
}

function renderEmptyState() {
    const grid = document.getElementById('rolesGrid');
    if (!grid) return;

    grid.innerHTML = `
        <div style="grid-column: 1/-1; text-align: center; padding: 60px 20px;">
            <i class="bi bi-shield" style="font-size: 64px; color: #d1d5db;"></i>
            <h5 style="margin-top: 20px; color: #6c757d;">No roles found</h5>
            <p class="text-muted">Create your first role to get started with permission management</p>
            <button class="btn-create" onclick="showCreateRoleModal()" style="margin-top: 15px;">
                <i class="bi bi-shield-plus"></i> Create Role
            </button>
        </div>
    `;
}

function showLoading() {
    const grid = document.getElementById('rolesGrid');
    if (!grid) return;

    grid.innerHTML = `
        <div style="grid-column: 1/-1; text-align: center; padding: 60px 20px;">
            <div class="spinner"></div>
            <p class="text-muted mt-3">Loading roles...</p>
        </div>
    `;
}

function hideLoading() {
    // Loading is removed when renderRoles is called
}

// ==================== MODAL FUNCTIONS ====================

function showCreateRoleModal() {
    currentRoleId = null;
    document.getElementById('roleModalTitle').textContent = 'Create New Role';
    document.getElementById('roleId').value = '';
    document.getElementById('roleName').value = '';
    document.getElementById('roleDescription').value = '';

    renderPermissions([]);
    document.getElementById('roleModal').classList.add('show');
    // Prevent body scrolling
    document.body.style.overflow = 'hidden';
}

async function editRole(roleId) {
    try {
        showLoading();

        const role = await window.apiClient.getRoleById(roleId);
        console.log('Role details:', role);

        currentRoleId = roleId;

        document.getElementById('roleModalTitle').textContent = 'Edit Role';
        document.getElementById('roleId').value = role.id || '';
        document.getElementById('roleName').value = role.name || '';
        document.getElementById('roleDescription').value = role.description || '';

        // Get permission IDs
        const permissionIds = (role.permissions || []).map(p =>
            typeof p === 'string' ? p : (p.id || p)
        );

        renderPermissions(permissionIds);
        document.getElementById('roleModal').classList.add('show');
        document.body.style.overflow = 'hidden';

    } catch (error) {
        console.error('Failed to load role details:', error);
        showError('Failed to load role details: ' + error.message);
    } finally {
        hideLoading();
    }
}

function renderPermissions(selectedPermissions = []) {
    const container = document.getElementById('permissionsContainer');

    if (!container) return;

    if (!allPermissions || allPermissions.length === 0) {
        container.innerHTML = '<p class="text-muted text-center">No permissions available</p>';
        return;
    }

    // Group permissions by category
    const grouped = allPermissions.reduce((acc, perm) => {
        const category = perm.category || perm.resource || 'General';
        if (!acc[category]) {
            acc[category] = [];
        }
        acc[category].push(perm);
        return acc;
    }, {});

    container.innerHTML = Object.entries(grouped).map(([category, perms]) => `
        <div class="permission-section">
            <h6>${escapeHtml(category)}</h6>
            <div class="permission-grid">
                ${perms.map(perm => {
                    const permId = perm.id || perm.name;
                    const isChecked = selectedPermissions.includes(permId) ||
                                     selectedPermissions.includes(perm.name);
                    return `
                        <label style="display: flex; align-items: center; gap: 5px; cursor: pointer;">
                            <input type="checkbox"
                                   class="permission-checkbox"
                                   value="${escapeHtml(permId)}"
                                   ${isChecked ? 'checked' : ''}>
                            <span style="font-size: 0.9rem;">${escapeHtml(perm.name || perm)}</span>
                        </label>
                    `;
                }).join('')}
            </div>
        </div>
    `).join('');

    // Add "Select All" option for each category
    addSelectAllFunctionality();
}

function addSelectAllFunctionality() {
    // This function can be extended to add "Select All" checkboxes
}

async function saveRole() {
    const name = document.getElementById('roleName').value.trim();
    if (!name) {
        showError('Role name is required');
        document.getElementById('roleName').focus();
        return;
    }

    // Validate name format (alphanumeric and underscores only)
    const nameRegex = /^[A-Za-z0-9_]+$/;
    if (!nameRegex.test(name)) {
        showError('Role name can only contain letters, numbers, and underscores');
        return;
    }

    const selectedPermissions = Array.from(document.querySelectorAll('.permission-checkbox:checked'))
        .map(cb => cb.value);

    const roleData = {
        name: name.toUpperCase(), // Convert to uppercase for consistency
        description: document.getElementById('roleDescription').value.trim() || null,
        permissions: selectedPermissions
    };

    console.log('Saving role:', roleData);

    // Show loading state on save button
    const saveBtn = document.querySelector('#roleModal .btn-primary');
    const originalText = saveBtn.innerHTML;
    saveBtn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Saving...';
    saveBtn.disabled = true;

    try {
        if (currentRoleId) {
            await window.apiClient.updateRole(currentRoleId, roleData);
            showSuccess('Role updated successfully');
        } else {
            await window.apiClient.createRole(roleData);
            showSuccess('Role created successfully');
        }

        closeRoleModal();
        await loadRoles();
        await loadRoleStats();

    } catch (error) {
        console.error('Failed to save role:', error);

        let errorMessage = 'Failed to save role: ';
        if (error.message.includes('409')) {
            errorMessage += 'Role with this name already exists';
        } else if (error.message.includes('400')) {
            errorMessage += 'Invalid role data. Please check all fields.';
        } else if (error.message.includes('403')) {
            errorMessage += 'You do not have permission to manage roles';
        } else {
            errorMessage += error.message;
        }

        showError(errorMessage);
    } finally {
        // Reset button
        saveBtn.innerHTML = originalText;
        saveBtn.disabled = false;
    }
}

function showDeleteModal(roleId, roleName) {
    deleteRoleId = roleId;
    document.getElementById('deleteRoleName').textContent = roleName;
    document.getElementById('deleteModal').classList.add('show');
    document.body.style.overflow = 'hidden';
}

async function confirmDelete() {
    if (!deleteRoleId) return;

    const deleteBtn = document.querySelector('#deleteModal .btn-danger');
    const originalText = deleteBtn.innerHTML;
    deleteBtn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Deleting...';
    deleteBtn.disabled = true;

    try {
        await window.apiClient.deleteRole(deleteRoleId);
        closeDeleteModal();
        showSuccess('Role deleted successfully');
        await loadRoles();
        await loadRoleStats();
    } catch (error) {
        console.error('Failed to delete role:', error);
        showError('Failed to delete role: ' + error.message);
    } finally {
        deleteBtn.innerHTML = originalText;
        deleteBtn.disabled = false;
    }
}

function closeRoleModal() {
    document.getElementById('roleModal').classList.remove('show');
    document.body.style.overflow = '';
}

function closeDeleteModal() {
    document.getElementById('deleteModal').classList.remove('show');
    deleteRoleId = null;
    document.body.style.overflow = '';
}

// ==================== UTILITY FUNCTIONS ====================

function isSystemRole(roleName) {
    const systemRoles = ['ADMIN', 'INSTRUCTOR', 'STUDENT', 'ROOT_ADMIN'];
    return systemRoles.includes(roleName);
}

function getRoleColor(roleName) {
    const colors = {
        'ADMIN': '#dc3545',
        'ROOT_ADMIN': '#dc3545',
        'INSTRUCTOR': '#28a745',
        'STUDENT': '#0d6efd',
        'default': '#6c757d'
    };
    return colors[roleName] || colors.default;
}

function getRoleIcon(roleName) {
    const icons = {
        'ADMIN': 'bi-shield-lock',
        'ROOT_ADMIN': 'bi-shield-lock-fill',
        'INSTRUCTOR': 'bi-person-badge',
        'STUDENT': 'bi-mortarboard',
        'default': 'bi-shield'
    };
    return icons[roleName] || icons.default;
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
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
window.loadRoles = loadRoles;
window.showCreateRoleModal = showCreateRoleModal;
window.editRole = editRole;
window.saveRole = saveRole;
window.showDeleteModal = showDeleteModal;
window.confirmDelete = confirmDelete;
window.closeRoleModal = closeRoleModal;
window.closeDeleteModal = closeDeleteModal;
window.showError = showError;
window.showSuccess = showSuccess;