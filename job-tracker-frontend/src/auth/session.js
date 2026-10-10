const TOKEN_KEY = 'token';

export function getToken() {
    return sessionStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
    sessionStorage.setItem(TOKEN_KEY, token);
}

export function clearToken() {
    sessionStorage.removeItem(TOKEN_KEY);
}

// Expiry as a timestamp in milliseconds, or null if there is no readable token.
export function getTokenExpiry(token = getToken()) {
    if (!token) return null;
    try {
        const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
        const { exp } = JSON.parse(atob(payload));
        return typeof exp === 'number' ? exp * 1000 : null;
    } catch {
        return null;
    }
}

export function isSessionValid() {
    const expiry = getTokenExpiry();
    return expiry !== null && expiry > Date.now();
}

// Older versions kept the token in localStorage; remove any leftover copy.
localStorage.removeItem(TOKEN_KEY);