// /js/createUser.js

document.addEventListener('DOMContentLoaded', function() {

    // Ensure apiClient is loaded
    if (!window.apiClient) {
        console.error('apiClient not found!');
        showError('API client not loaded. Please refresh the page or contact support.');
        return;
    }

    const form = document.getElementById('createUserForm');
    const submitBtn = document.getElementById('submitBtn');

    // Live preview elements
    const previewName = document.getElementById('previewName');
    const previewEmail = document.getElementById('previewEmail');
    const previewRole = document.getElementById('previewRole');
    const previewAvatar = document.querySelector('.preview-avatar');

    // Input fields
    const firstNameInput = document.getElementById('firstName');
    const lastNameInput = document.getElementById('lastName');
    const emailInput = document.getElementById('email');
    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    const roleInput = document.getElementById('userRole');
    const phoneInput = document.getElementById('phoneNumber');
    const bioInput = document.getElementById('bio');

    // Password strength indicator
    const passwordStrengthBar = document.getElementById('passwordStrengthBar');
    const passwordStrengthText = document.getElementById('passwordStrengthText');
    const togglePasswordBtn = document.getElementById('togglePassword');

    // Auto-generate username from email
    if (emailInput) {
        emailInput.addEventListener('input', function() {
            if (usernameInput && !usernameInput.value) {
                usernameInput.value = this.value.split('@')[0];
            }
            updatePreview();
        });
    }

    // Password strength checker
    if (passwordInput) {
        passwordInput.addEventListener('input', checkPasswordStrength);
    }

    // Password toggle show/hide
    if (togglePasswordBtn) {
        togglePasswordBtn.addEventListener('click', function() {
            const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
            passwordInput.setAttribute('type', type);
            this.querySelector('i').className = type === 'password' ? 'bi bi-eye' : 'bi bi-eye-slash';
        });
    }

    // Update preview on input
    [firstNameInput, lastNameInput, emailInput, roleInput].forEach(el => {
        if (el) el.addEventListener('input', updatePreview);
    });

    function updatePreview() {
        if (!previewName || !previewEmail || !previewRole || !previewAvatar) return;

        const firstName = firstNameInput?.value || 'John';
        const lastName = lastNameInput?.value || 'Doe';
        const email = emailInput?.value || 'john.doe@example.com';
        const role = roleInput?.value || 'STUDENT';

        previewName.textContent = `${firstName} ${lastName}`;
        previewEmail.textContent = email;
        previewRole.textContent = role;
        previewRole.className = `role-badge role-${role.toLowerCase()}`;
        previewAvatar.textContent = `${firstName.charAt(0)}${lastName.charAt(0)}`.toUpperCase();
    }

    function checkPasswordStrength() {
        const password = passwordInput.value;
        if (!password) {
            passwordStrengthBar.style.width = '0';
            passwordStrengthText.textContent = 'Optional. Minimum 8 characters if provided';
            passwordStrengthText.className = 'password-strength-text';
            return;
        }

        let strength = 0;
        if (password.length >= 8) strength++;
        if (password.match(/[a-z]+/)) strength++;
        if (password.match(/[A-Z]+/)) strength++;
        if (password.match(/[0-9]+/)) strength++;
        if (password.match(/[$@#&!]+/)) strength++;

        const strengthBar = document.querySelector('.password-strength-bar');
        const strengthText = document.querySelector('.password-strength-text');

        if (strength <= 2) {
            strengthBar.style.width = '33.33%';
            strengthBar.style.backgroundColor = '#dc3545';
            strengthText.textContent = 'Weak password';
            strengthText.style.color = '#dc3545';
        } else if (strength <= 4) {
            strengthBar.style.width = '66.66%';
            strengthBar.style.backgroundColor = '#ffc107';
            strengthText.textContent = 'Medium password';
            strengthText.style.color = '#856404';
        } else {
            strengthBar.style.width = '100%';
            strengthBar.style.backgroundColor = '#28a745';
            strengthText.textContent = 'Strong password';
            strengthText.style.color = '#28a745';
        }
    }

    // Get current user info for X-Auth-User header
    async function getCurrentUserId() {
        try {
            const user = await window.apiClient.getCurrentUser();
            return user?.id || user?.email || 'system';
        } catch (error) {
            console.warn('Could not get current user:', error);
            return 'system';
        }
    }

    // Form submission
    form.addEventListener('submit', async function(e) {
        e.preventDefault();

        // Validate required fields
        const firstName = firstNameInput?.value.trim();
        const lastName = lastNameInput?.value.trim();
        const email = emailInput?.value.trim();
        const username = usernameInput?.value.trim() || email?.split('@')[0];
        const role = roleInput?.value;
        const password = passwordInput?.value.trim();

        if (!firstName || !lastName || !email || !role) {
            showError('Please fill in all required fields');
            return;
        }

        // Validate field lengths
        if (firstName.length < 2) {
            showError('First name must be at least 2 characters');
            firstNameInput?.focus();
            return;
        }

        if (lastName.length < 2) {
            showError('Last name must be at least 2 characters');
            lastNameInput?.focus();
            return;
        }

        if (username.length < 3) {
            showError('Username must be at least 3 characters');
            usernameInput?.focus();
            return;
        }

        // Validate email
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(email)) {
            showError('Please enter a valid email address');
            emailInput?.focus();
            return;
        }

        // Validate password if provided
        if (password && password.length < 8) {
            showError('Password must be at least 8 characters if provided');
            passwordInput?.focus();
            return;
        }

        // Prepare payload - matching UserCreateRequest DTO exactly
        const payload = {
            firstName: firstName,
            lastName: lastName,
            email: email,
            username: username,
            userType: role  // This maps to User.UserType enum
        };

        // Only include password if provided (it's optional in DTO)
        if (password) {
            payload.password = password;
        }

        console.log('Creating user with data:', payload);

        // Show loading state
        const originalText = submitBtn.innerHTML;
        submitBtn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Creating...';
        submitBtn.disabled = true;

        try {
            // Get current user ID for X-Auth-User header
            const currentUserId = await getCurrentUserId();

            // Make the API call
            const response = await window.apiClient.request('/api/v1/users', {
                method: 'POST',
                body: JSON.stringify(payload),
                headers: {
                    'X-Auth-User': currentUserId
                }
            });

            console.log('User created:', response);
            showSuccess('User created successfully!');

            // Redirect after short delay
            setTimeout(() => {
                window.location.href = '/admin/users?success=User created successfully';
            }, 1500);

        } catch (err) {
            console.error('Failed to create user:', err);

            let msg = 'Failed to create user: ';
            if (err.message.includes('409')) {
                msg += 'User with this email or username already exists';
            } else if (err.message.includes('400')) {
                msg += 'Invalid user data. Please check all fields.';
            } else if (err.message.includes('403')) {
                msg += 'You do not have permission to create users';
            } else {
                msg += err.message;
            }

            showError(msg);

            // Reset button
            submitBtn.innerHTML = originalText;
            submitBtn.disabled = false;
        }
    });

    // Alerts
    function showError(message) {
        const alertBox = document.getElementById('errorAlert');
        const msgEl = document.getElementById('errorMessage');
        if (alertBox && msgEl) {
            msgEl.textContent = message;
            alertBox.style.display = 'block';
            setTimeout(() => alertBox.style.display = 'none', 5000);
        } else {
            alert('Error: ' + message);
        }
    }

    function showSuccess(message) {
        const alertBox = document.getElementById('successAlert');
        const msgEl = document.getElementById('successMessage');
        if (alertBox && msgEl) {
            msgEl.textContent = message;
            alertBox.style.display = 'block';
            setTimeout(() => alertBox.style.display = 'none', 3000);
        } else {
            alert('Success: ' + message);
        }
    }

    // Initial preview
    updatePreview();
});