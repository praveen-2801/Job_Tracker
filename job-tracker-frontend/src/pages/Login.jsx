import { useState } from 'react';
import { useNavigate, Link, useSearchParams } from 'react-router-dom';
import api from '../api/axiosConfig';
import { setToken } from '../auth/session';
import { readAuthError } from '../auth/authErrors';
import PasswordInput from '../components/PasswordInput';

function Login() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [locked, setLocked] = useState(false);
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const sessionEnded = searchParams.get('expired') === '1';

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setLocked(false);

        if (!username.trim() || !password) {
            setError('Please enter your username and password');
            return;
        }

        setLoading(true);
        try {
            const response = await api.post('/auth/login', {
                username: username.trim(),
                password,
            });
            setToken(response.data.token);
            navigate('/dashboard');
        } catch (err) {
            console.error(err);
            const { status, message } = readAuthError(err);
            setLocked(status === 423);
            setError(message);
            setPassword('');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-page">
            <div className="auth-card">
                <h2>Welcome back</h2>
                {sessionEnded && !error && (
                    <div className="info-banner">Your session ended. Please sign in again.</div>
                )}
                {error && (
                    <div className={locked ? 'warning-banner' : 'error-banner'} role="alert">
                        {error}
                    </div>
                )}
                <form onSubmit={handleSubmit} noValidate>
                    <div className="field-group">
                        <label htmlFor="username">Username</label>
                        <input
                            id="username"
                            type="text"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            autoComplete="username"
                            disabled={loading}
                        />
                    </div>
                    <div className="field-group">
                        <label htmlFor="password">Password</label>
                        <PasswordInput
                            id="password"
                            name="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            autoComplete="current-password"
                            disabled={loading}
                        />
                    </div>
                    <button type="submit" className="btn-primary" disabled={loading}>
                        {loading ? 'Signing in...' : 'Sign in'}
                    </button>
                </form>
                <p className="auth-switch">
                    Don&apos;t have an account? <Link to="/register">Register</Link>
                </p>
            </div>
        </div>
    );
}

export default Login;