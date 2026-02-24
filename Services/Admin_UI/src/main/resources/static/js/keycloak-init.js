const keycloak = new Keycloak({
    url: 'http://localhost:9098',
    realm: 'lms-realm',
    clientId: 'lms-frontend'
});

window.keycloak = keycloak;

keycloak.init({
    onLoad: 'check-sso',
    silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
    pkceMethod: 'S256'
}).then(authenticated => {
    if (authenticated) {
        console.log('Authenticated with Keycloak');
        window.keycloakToken = keycloak.token;
        sessionStorage.setItem('access_token', keycloak.token);

        setInterval(() => {
            keycloak.updateToken(30).then(refreshed => {
                if (refreshed) {
                    window.keycloakToken = keycloak.token;
                    sessionStorage.setItem('access_token', keycloak.token);
                    if (window.apiClient) window.apiClient.setAccessToken(window.keycloakToken);
                }
            }).catch(() => console.log('Failed to refresh token'));
        }, 60000);
    } else {
        console.log('Not authenticated');
    }
}).catch(err => console.error('Keycloak init failed:', err));