import { useState } from 'react';

function PasswordInput({ id, name, value, onChange, onFocus, autoComplete, invalid, describedBy, disabled }) {
    const [visible, setVisible] = useState(false);

    return (
        <div className="password-wrap">
            <input
                id={id}
                name={name}
                type={visible ? 'text' : 'password'}
                value={value}
                onChange={onChange}
                onFocus={onFocus}
                autoComplete={autoComplete}
                aria-invalid={invalid ? 'true' : undefined}
                aria-describedby={describedBy}
                disabled={disabled}
            />
            <button
                type="button"
                className="password-toggle"
                onClick={() => setVisible((v) => !v)}
                aria-pressed={visible}
                aria-label={visible ? 'Hide password' : 'Show password'}
            >
                {visible ? 'Hide' : 'Show'}
            </button>
        </div>
    );
}

export default PasswordInput;