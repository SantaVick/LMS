// /js/admin/settings.js

// ==================== STATE MANAGEMENT ====================
let currentTab = 'general';
let settingsData = {};

// ==================== INITIALIZATION ====================
document.addEventListener('DOMContentLoaded', function() {
    // Wait for apiClient to be available
    waitForApiClient()
        .then(() => {
            console.log('API Client ready, initializing settings...');
            loadSystemSettings();
            loadApiKeys();

            // Setup form submissions
            setupFormSubmissions();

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
                const modal = document.getElementById('generateApiKeyModal');
                if (event.target === modal) {
                    closeApiKeyModal();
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

function setupFormSubmissions() {
    // General Settings Form
    const generalForm = document.getElementById('generalSettingsForm');
    if (generalForm) {
        generalForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            await saveGeneralSettings();
        });
    }

    // Security Settings Form
    const securityForm = document.getElementById('securitySettingsForm');
    if (securityForm) {
        securityForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            await saveSecuritySettings();
        });
    }

    // Email Settings Form
    const emailForm = document.getElementById('emailSettingsForm');
    if (emailForm) {
        emailForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            await saveEmailSettings();
        });
    }
}

// ==================== LOADING FUNCTIONS ====================

async function loadSystemSettings() {
    try {
        showLoading('settings');

        const settings = await window.apiClient.getSystemSettings();
        console.log('System settings loaded:', settings);

        settingsData = settings || {};
        populateSettings(settingsData);

    } catch (error) {
        console.error('Failed to load settings:', error);

        if (error.message && (
            error.message.includes('Session expired') ||
            error.message.includes('Authentication required')
        )) {
            return;
        }

        showError('Failed to load settings: ' + (error.message || 'Unknown error'));
        // Load default values
        populateSettings(getDefaultSettings());
    } finally {
        hideLoading('settings');
    }
}

async function loadApiKeys() {
    try {
        const apiKeys = await window.apiClient.getApiKeys();
        console.log('API keys loaded:', apiKeys);

        renderApiKeys(apiKeys || []);

    } catch (error) {
        console.error('Failed to load API keys:', error);
        renderApiKeys([]);
    }
}

// ==================== DEFAULT SETTINGS ====================

function getDefaultSettings() {
    return {
        // General settings
        platformName: 'LearnHub',
        supportEmail: 'support@learnhub.com',
        defaultLanguage: 'en',
        timeZone: 'UTC',
        publicBrowsing: true,
        allowRegistration: true,

        // Security settings
        sessionTimeout: 30,
        maxLoginAttempts: 5,
        passwordPolicy: 'standard',
        enforceHttps: false,
        enable2fa: false,

        // Email settings
        smtpServer: '',
        smtpPort: 587,
        encryption: 'tls',
        smtpUsername: '',
        fromEmail: '',
        fromName: 'LearnHub'
    };
}

// ==================== POPULATE SETTINGS ====================

function populateSettings(settings) {
    // General settings
    setFieldValue('platformName', settings.platformName, 'LearnHub');
    setFieldValue('supportEmail', settings.supportEmail, 'support@learnhub.com');
    setFieldValue('defaultLanguage', settings.defaultLanguage, 'en');
    setFieldValue('timeZone', settings.timeZone, 'UTC');
    setFieldChecked('publicBrowsing', settings.publicBrowsing, true);
    setFieldChecked('allowRegistration', settings.allowRegistration, true);

    // Security settings
    setFieldValue('sessionTimeout', settings.sessionTimeout, 30);
    setFieldValue('maxLoginAttempts', settings.maxLoginAttempts, 5);
    setFieldValue('passwordPolicy', settings.passwordPolicy, 'standard');
    setFieldChecked('enforceHttps', settings.enforceHttps, false);
    setFieldChecked('enable2fa', settings.enable2fa, false);

    // Email settings
    setFieldValue('smtpServer', settings.smtpServer, '');
    setFieldValue('smtpPort', settings.smtpPort, 587);
    setFieldValue('encryption', settings.encryption, 'tls');
    setFieldValue('smtpUsername', settings.smtpUsername, '');
    setFieldValue('fromEmail', settings.fromEmail, '');
    setFieldValue('fromName', settings.fromName, 'LearnHub');

    // Don't populate password field for security
    document.getElementById('smtpPassword').value = '';
}

function setFieldValue(id, value, defaultValue) {
    const element = document.getElementById(id);
    if (element) {
        element.value = value !== undefined && value !== null ? value : defaultValue;
    }
}

function setFieldChecked(id, value, defaultValue) {
    const element = document.getElementById(id);
    if (element) {
        element.checked = value !== undefined && value !== null ? value : defaultValue;
    }
}

// ==================== RENDER FUNCTIONS ====================

function renderApiKeys(apiKeys) {
    const tbody = document.getElementById('apiKeysTable');
    if (!tbody) return;

    if (!apiKeys || apiKeys.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="6" class="text-center text-muted" style="padding: 30px;">
                    <i class="bi bi-key" style="font-size: 48px; color: #6c757d;"></i>
                    <p class="mt-3">No API keys found</p>
                    <button class="btn-primary" onclick="showGenerateApiKeyModal()" style="margin-top: 10px;">
                        <i class="bi bi-plus-circle"></i> Generate First Key
                    </button>
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = apiKeys.map(key => `
        <tr>
            <td>
                <strong>${escapeHtml(key.name || 'Unnamed')}</strong>
                <br>
                <small class="text-muted">${escapeHtml(key.description || '')}</small>
            </td>
            <td>
                <code style="background: #f8f9fa; padding: 4px 8px; border-radius: 4px;">
                    ${maskApiKey(key.key || key)}
                </code>
                <button class="btn-icon" onclick="copyApiKey('${escapeHtml(key.key || key)}')"
                        style="background: none; border: none; color: #667eea; margin-left: 5px;"
                        title="Copy API Key">
                    <i class="bi bi-files"></i>
                </button>
            </td>
            <td>${formatDate(key.createdAt)}</td>
            <td>${key.lastUsed ? formatDate(key.lastUsed) : 'Never'}</td>
            <td>
                <span class="badge ${key.active !== false ? 'badge-success' : 'badge-danger'}">
                    ${key.active !== false ? 'Active' : 'Revoked'}
                </span>
            </td>
            <td>
                <button class="btn-danger" style="padding: 5px 10px; font-size: 0.8rem;"
                        onclick="revokeApiKey('${key.id}')"
                        ${key.active === false ? 'disabled' : ''}>
                    <i class="bi bi-x-circle"></i> Revoke
                </button>
            </td>
        </tr>
    `).join('');
}

// ==================== SAVE FUNCTIONS ====================

async function saveGeneralSettings() {
    const settings = {
        platformName: document.getElementById('platformName')?.value,
        supportEmail: document.getElementById('supportEmail')?.value,
        defaultLanguage: document.getElementById('defaultLanguage')?.value,
        timeZone: document.getElementById('timeZone')?.value,
        publicBrowsing: document.getElementById('publicBrowsing')?.checked,
        allowRegistration: document.getElementById('allowRegistration')?.checked
    };

    await saveSettings('general', settings);
}

async function saveSecuritySettings() {
    const settings = {
        sessionTimeout: parseInt(document.getElementById('sessionTimeout')?.value) || 30,
        maxLoginAttempts: parseInt(document.getElementById('maxLoginAttempts')?.value) || 5,
        passwordPolicy: document.getElementById('passwordPolicy')?.value,
        enforceHttps: document.getElementById('enforceHttps')?.checked,
        enable2fa: document.getElementById('enable2fa')?.checked
    };

    await saveSettings('security', settings);
}

async function saveEmailSettings() {
    const settings = {
        smtpServer: document.getElementById('smtpServer')?.value,
        smtpPort: parseInt(document.getElementById('smtpPort')?.value) || 587,
        encryption: document.getElementById('encryption')?.value,
        smtpUsername: document.getElementById('smtpUsername')?.value,
        fromEmail: document.getElementById('fromEmail')?.value,
        fromName: document.getElementById('fromName')?.value
    };

    // Only include password if provided
    const password = document.getElementById('smtpPassword')?.value;
    if (password) {
        settings.smtpPassword = password;
    }

    await saveSettings('email', settings);
}

async function saveSettings(type, data) {
    const saveBtn = getActiveSubmitButton();
    const originalText = saveBtn ? saveBtn.innerHTML : 'Save';

    if (saveBtn) {
        saveBtn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Saving...';
        saveBtn.disabled = true;
    }

    try {
        console.log(`Saving ${type} settings:`, data);

        await window.apiClient.updateSystemSettings(type, data);

        showSuccess(`${type.charAt(0).toUpperCase() + type.slice(1)} settings saved successfully`);

        // Refresh settings after save
        await loadSystemSettings();

    } catch (error) {
        console.error(`Failed to save ${type} settings:`, error);

        let errorMessage = `Failed to save ${type} settings: `;
        if (error.message.includes('400')) {
            errorMessage += 'Invalid settings data';
        } else if (error.message.includes('403')) {
            errorMessage += 'You do not have permission to change settings';
        } else {
            errorMessage += error.message;
        }

        showError(errorMessage);
    } finally {
        if (saveBtn) {
            saveBtn.innerHTML = originalText;
            saveBtn.disabled = false;
        }
    }
}

function getActiveSubmitButton() {
    const activePane = document.querySelector('.tab-pane.active');
    if (!activePane) return null;

    return activePane.querySelector('button[type="submit"]');
}

// ==================== API KEY FUNCTIONS ====================

function showGenerateApiKeyModal() {
    document.getElementById('apiKeyName').value = '';
    document.getElementById('generateApiKeyModal').classList.add('show');
    document.body.style.overflow = 'hidden';
}

function closeApiKeyModal() {
    document.getElementById('generateApiKeyModal').classList.remove('show');
    document.body.style.overflow = '';
}

async function generateApiKey() {
    const name = document.getElementById('apiKeyName')?.value.trim();
    if (!name) {
        showError('Please enter a key name');
        document.getElementById('apiKeyName')?.focus();
        return;
    }

    const generateBtn = document.querySelector('#generateApiKeyModal .btn-primary');
    const originalText = generateBtn.innerHTML;
    generateBtn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Generating...';
    generateBtn.disabled = true;

    try {
        await window.apiClient.generateApiKey(name);
        closeApiKeyModal();
        showSuccess('API key generated successfully');
        await loadApiKeys();
    } catch (error) {
        console.error('Failed to generate API key:', error);
        showError('Failed to generate API key: ' + error.message);
    } finally {
        generateBtn.innerHTML = originalText;
        generateBtn.disabled = false;
    }
}

async function revokeApiKey(keyId) {
    if (!confirm('Are you sure you want to revoke this API key? This action cannot be undone.')) {
        return;
    }

    try {
        await window.apiClient.revokeApiKey(keyId);
        showSuccess('API key revoked successfully');
        await loadApiKeys();
    } catch (error) {
        console.error('Failed to revoke API key:', error);
        showError('Failed to revoke API key: ' + error.message);
    }
}

// ==================== EMAIL TEST FUNCTION ====================

async function testEmailConfig() {
    const testBtn = document.querySelector('button[onclick="testEmailConfig()"]');
    const originalText = testBtn.innerHTML;
    testBtn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Testing...';
    testBtn.disabled = true;

    try {
        const settings = {
            smtpServer: document.getElementById('smtpServer')?.value,
            smtpPort: parseInt(document.getElementById('smtpPort')?.value) || 587,
            encryption: document.getElementById('encryption')?.value,
            smtpUsername: document.getElementById('smtpUsername')?.value,
            fromEmail: document.getElementById('fromEmail')?.value,
            fromName: document.getElementById('fromName')?.value
        };

        const password = document.getElementById('smtpPassword')?.value;
        if (password) {
            settings.smtpPassword = password;
        }

        await window.apiClient.testEmailSettings(settings);
        showSuccess('Email configuration test successful! Check your inbox.');
    } catch (error) {
        console.error('Email test failed:', error);
        showError('Email test failed: ' + error.message);
    } finally {
        testBtn.innerHTML = originalText;
        testBtn.disabled = false;
    }
}

// ==================== MAINTENANCE FUNCTIONS ====================

async function clearCache() {
    if (!confirm('Are you sure you want to clear the system cache? This may temporarily slow down the system.')) {
        return;
    }

    const btn = event.target;
    const originalText = btn.innerHTML;
    btn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Clearing...';
    btn.disabled = true;

    try {
        await window.apiClient.clearSystemCache();
        showSuccess('Cache cleared successfully');
    } catch (error) {
        console.error('Failed to clear cache:', error);
        showError('Failed to clear cache: ' + error.message);
    } finally {
        btn.innerHTML = originalText;
        btn.disabled = false;
    }
}

async function createBackup() {
    const btn = event.target;
    const originalText = btn.innerHTML;
    btn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Creating backup...';
    btn.disabled = true;

    try {
        await window.apiClient.createDatabaseBackup();
        showSuccess('Database backup initiated successfully. You will be notified when complete.');
    } catch (error) {
        console.error('Failed to create backup:', error);
        showError('Failed to create backup: ' + error.message);
    } finally {
        btn.innerHTML = originalText;
        btn.disabled = false;
    }
}

function downloadLogs() {
    try {
        window.location.href = '/api/v1/admin/logs/download';
        showSuccess('Log download started');
    } catch (error) {
        console.error('Failed to download logs:', error);
        showError('Failed to download logs: ' + error.message);
    }
}

async function restartSystem() {
    if (!confirm('WARNING: This will restart all services and may cause brief downtime. Continue?')) {
        return;
    }

    const btn = event.target;
    const originalText = btn.innerHTML;
    btn.innerHTML = '<i class="bi bi-arrow-clockwise spin"></i> Restarting...';
    btn.disabled = true;

    try {
        await window.apiClient.restartSystem();
        showSuccess('System restart initiated. The page will reload in 30 seconds.');

        // Reload page after 30 seconds
        setTimeout(() => {
            window.location.reload();
        }, 30000);
    } catch (error) {
        console.error('Failed to restart system:', error);
        showError('Failed to restart system: ' + error.message);
        btn.innerHTML = originalText;
        btn.disabled = false;
    }
}

// ==================== TAB FUNCTIONS ====================

function switchTab(tabId, event) {
    if (event) {
        document.querySelectorAll('.tab-btn').forEach(btn => btn.classList.remove('active'));
        event.target.classList.add('active');
    }

    document.querySelectorAll('.tab-pane').forEach(pane => pane.classList.remove('active'));

    const selectedPane = document.getElementById(tabId);
    if (selectedPane) {
        selectedPane.classList.add('active');
        currentTab = tabId;
    }

    // Load data for specific tabs if needed
    if (tabId === 'api') {
        loadApiKeys();
    }
}

// ==================== UTILITY FUNCTIONS ====================

function maskApiKey(key) {
    if (!key) return '';
    if (key.length <= 8) return '••••••••';

    const visibleStart = 4;
    const visibleEnd = 4;
    const maskedLength = key.length - visibleStart - visibleEnd;

    return key.substring(0, visibleStart) +
           '•'.repeat(Math.min(maskedLength, 8)) +
           key.substring(key.length - visibleEnd);
}

function copyApiKey(key) {
    navigator.clipboard.writeText(key).then(() => {
        showSuccess('API key copied to clipboard');
    }).catch(() => {
        showError('Failed to copy API key');
    });
}

function formatDate(dateString) {
    if (!dateString) return 'N/A';

    try {
        const date = new Date(dateString);
        if (isNaN(date.getTime())) return 'Invalid date';

        return date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    } catch {
        return 'Invalid date';
    }
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function refreshSettings() {
    loadSystemSettings();
    loadApiKeys();
    showSuccess('Settings refreshed');
}

// ==================== LOADING STATES ====================

function showLoading(section) {
    if (section === 'api') {
        const tbody = document.getElementById('apiKeysTable');
        if (tbody) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="6" class="text-center" style="padding: 30px;">
                        <div class="spinner"></div>
                        <p class="text-muted mt-3">Loading API keys...</p>
                    </td>
                </tr>
            `;
        }
    }
}

function hideLoading(section) {
    // Loading is removed when content is rendered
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
window.switchTab = switchTab;
window.refreshSettings = refreshSettings;
window.showGenerateApiKeyModal = showGenerateApiKeyModal;
window.closeApiKeyModal = closeApiKeyModal;
window.generateApiKey = generateApiKey;
window.revokeApiKey = revokeApiKey;
window.testEmailConfig = testEmailConfig;
window.clearCache = clearCache;
window.createBackup = createBackup;
window.downloadLogs = downloadLogs;
window.restartSystem = restartSystem;
window.copyApiKey = copyApiKey;
window.showError = showError;
window.showSuccess = showSuccess;