import axios from 'axios';
import { clearToken, getToken } from '../auth/session';

const api = axios.create({
    baseURL: import.meta.env.VITE_API_URL ?? '/api',
});

api.interceptors.request.use((config) => {
    const token = getToken();
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

// If the backend says the token is no longer valid, end the session cleanly.
api.interceptors.response.use(
    (response) => response,
    (error) => {
        const isAuthCall = error.config?.url?.startsWith('/auth/');
        if (error.response?.status === 401 && !isAuthCall) {
            clearToken();
            window.location.assign('/login?expired=1');
        }
        return Promise.reject(error);
    }
);

export default api;