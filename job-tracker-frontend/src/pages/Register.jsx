import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import api from '../api/axiosConfig';
import { setToken } from '../auth/session';
import { validateRegistration } from '../auth/validation';
import { readAuthError } from '../auth/authErrors';
import PasswordInput from '../components/PasswordInput';
import PasswordChecklist from '../components/PasswordChecklist';

const EMPTY_FORM = { username: '', email: '', password: '', confirmPassword: '' };
const FIELD_ORDER = ['username', 'email', 'password', 'confirmPassword'];

function FieldErrors({ id, errors }) {
    if (!errors || errors.length === 0) return null;
    return (
        <div id={id}>
            {errors.map((message) => (
                <p key={message} className="field-error">{message}</p>
            ))}
        </div>
    );
}

function Register() {
    const [form, setForm] = useState(EMPTY_FORM);
    const [fieldErrors, setFieldErrors] = useState({});
    const [banner, setBanner] = useState('');
    const [loading, setLoading] = useState(false);
    const [rulesVisible, setRulesVisible] = useState(false);
    const navigate = useNavigate();

    const passwordsMatch = form.confirmPassword.length > 0 && form.password === form.confirmPassword;

    const handleChange = (e) => {
        const { name, value } = e.target;
        setForm((prev) => ({ ...prev, [name]: value }));
        // Editing a field clears that field's error
        setFieldErrors((prev) => {
            if (!prev[name]) return prev;
            const next = { ...prev };
            delete next[name];
            return next;
        });
    };

    const focusFirstError = (errors) => {
        const first = FIELD_ORDER.find((field) => errors[field]);
        if (first) document.getElementById(first)?.focus();
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setBanner('');

        const clientErrors = validateRegistration(form);
        if (Object.keys(clientErrors).length > 0) {
            setFieldErrors(clientErrors);
            focusFirstError(clientErrors);
            return;
        }

        setFieldErrors({});
        setLoading(true);
        try {
            const response = await api.post('/auth/register', {
                username: form.username.trim(),
                email: form.email.trim().toLowerCase(),
                password: form.password,
                confirmPassword: form.confirmPassword,
            });
            setToken(response.data.token);
            navigate('/dashboard');
        } catch (err) {
            console.error(err);
            const { message, fieldErrors: serverErrors } = readAuthError(err);
            setFieldErrors(serverErrors);
            setBanner(message);
            focusFirstError(serverErrors);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-page">
            <div className="auth-card">
                <h2>Create your account</h2>
                {banner && <div className="error-banner" role="alert">{banner}</div>}
                <form onSubmit={handleSubmit} noValidate>
                    <div className="field-group">
                        <label htmlFor="username">Username</label>
                        <input
                            id="username"
                            name="username"
                            type="text"
                            value={form.username}
                            onChange={handleChange}
                            autoComplete="username"
                            aria-invalid={fieldErrors.username ? 'true' : undefined}
                            aria-describedby={fieldErrors.username ? 'username-error' : undefined}
                            disabled={loading}
                        />
                        <FieldErrors id="username-error" errors={fieldErrors.username} />
                        {!fieldErrors.username && (
                            <p className="field-hint">3 to 30 characters: letters, digits and underscores.</p>
                        )}
                    </div>

                    <div className="field-group">
                        <label htmlFor="email">Email</label>
                        <input
                            id="email"
                            name="email"
                            type="email"
                            value={form.email}
                            onChange={handleChange}
                            autoComplete="email"
                            aria-invalid={fieldErrors.email ? 'true' : undefined}
                            aria-describedby={fieldErrors.email ? 'email-error' : undefined}
                            disabled={loading}
                        />
                        <FieldErrors id="email-error" errors={fieldErrors.email} />
                    </div>

                    <div className="field-group">
                        <label htmlFor="password">Password</label>
                        <PasswordInput
                            id="password"
                            name="password"
                            value={form.password}
                            onChange={handleChange}
                            onFocus={() => setRulesVisible(true)}
                            autoComplete="new-password"
                            invalid={Boolean(fieldErrors.password)}
                            describedBy={fieldErrors.password ? 'password-error' : undefined}
                            disabled={loading}
                        />
                        <FieldErrors id="password-error" errors={fieldErrors.password} />
                        {rulesVisible && (
                            <PasswordChecklist password={form.password} username={form.username} />
                        )}
                    </div>

                    <div className="field-group">
                        <label htmlFor="confirmPassword">Confirm password</label>
                        <PasswordInput
                            id="confirmPassword"
                            name="confirmPassword"
                            value={form.confirmPassword}
                            onChange={handleChange}
                            autoComplete="new-password"
                            invalid={Boolean(fieldErrors.confirmPassword)}
                            describedBy={fieldErrors.confirmPassword ? 'confirm-error' : undefined}
                            disabled={loading}
                        />
                        <FieldErrors id="confirm-error" errors={fieldErrors.confirmPassword} />
                        {!fieldErrors.confirmPassword && form.confirmPassword && (
                            passwordsMatch
                                ? <p className="field-success">Passwords match</p>
                                : <p className="field-error">Passwords do not match</p>
                        )}
                    </div>

                    <button type="submit" className="btn-primary" disabled={loading}>
                        {loading ? 'Creating account...' : 'Register'}
                    </button>
                </form>
                <p className="auth-switch">
                    Already have an account? <Link to="/login">Sign in</Link>
                </p>
            </div>
        </div>
    );
}

export default Register;