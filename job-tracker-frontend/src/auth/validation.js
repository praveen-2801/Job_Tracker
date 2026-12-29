export const USERNAME_REGEX = /^[A-Za-z0-9_]+$/;
export const EMAIL_REGEX = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

const MIN_LENGTH = 8;
const MAX_LENGTH = 64;

// Mirrors the backend PasswordPolicyValidator so users get live feedback while typing.
export const passwordRules = [
    {
        id: 'length',
        label: `${MIN_LENGTH} to ${MAX_LENGTH} characters`,
        test: (pw) => pw.length >= MIN_LENGTH && pw.length <= MAX_LENGTH,
    },
    { id: 'upper', label: 'One uppercase letter', test: (pw) => /[A-Z]/.test(pw) },
    { id: 'lower', label: 'One lowercase letter', test: (pw) => /[a-z]/.test(pw) },
    { id: 'digit', label: 'One digit', test: (pw) => /\d/.test(pw) },
    { id: 'special', label: 'One special character', test: (pw) => /[^A-Za-z0-9]/.test(pw) },
    { id: 'nospace', label: 'No spaces', test: (pw) => !/\s/.test(pw) },
    {
        id: 'username',
        label: 'Does not contain your username',
        test: (pw, username) =>
            !username || !username.trim() || !pw.toLowerCase().includes(username.trim().toLowerCase()),
    },
];

export function getPasswordStrength(password, username) {
    const passed = passwordRules.filter((rule) => rule.test(password, username)).length;
    const ratio = password ? passed / passwordRules.length : 0;
    if (ratio === 1) return { ratio, level: 'good', label: 'Meets all requirements' };
    if (ratio >= 0.6) return { ratio, level: 'fair', label: 'Getting there' };
    return { ratio, level: 'weak', label: 'Weak' };
}

// Returns { fieldName: [messages] }, the same shape the backend sends in "fieldErrors".
export function validateRegistration({ username, email, password, confirmPassword }) {
    const errors = {};
    const add = (field, message) => {
        if (!errors[field]) errors[field] = [];
        errors[field].push(message);
    };

    const name = username.trim();
    if (!name) {
        add('username', 'Username is required');
    } else {
        if (name.length < 3 || name.length > 30) {
            add('username', 'Username must be between 3 and 30 characters');
        }
        if (!USERNAME_REGEX.test(name)) {
            add('username', 'Only letters, digits and underscores are allowed');
        }
    }

    const mail = email.trim().toLowerCase();
    if (!mail) {
        add('email', 'Email is required');
    } else if (mail.length > 254 || !EMAIL_REGEX.test(mail)) {
        add('email', 'Please provide a valid email address');
    }

    if (!password) {
        add('password', 'Password is required');
    } else if (passwordRules.some((rule) => !rule.test(password, name))) {
        add('password', 'Password does not meet all the requirements');
    }

    if (!confirmPassword) {
        add('confirmPassword', 'Please confirm your password');
    } else if (password !== confirmPassword) {
        add('confirmPassword', 'Passwords do not match');
    }

    return errors;
}