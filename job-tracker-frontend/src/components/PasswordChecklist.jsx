import { passwordRules, getPasswordStrength } from '../auth/validation';

function PasswordChecklist({ password, username }) {
    const strength = getPasswordStrength(password, username);

    return (
        <div className="pw-checklist">
            <div className="strength" aria-hidden="true">
                <div
                    className={`strength-bar ${strength.level}`}
                    style={{ width: `${Math.round(strength.ratio * 100)}%` }}
                />
            </div>
            <p className="strength-label">{password ? strength.label : 'Password requirements'}</p>
            <ul className="pw-rules">
                {passwordRules.map((rule) => {
                    const met = rule.test(password, username);
                    return (
                        <li key={rule.id} className={met ? 'met' : ''}>
                            <span className="mark" aria-hidden="true">{met ? '✓' : ''}</span>
                            <span>{rule.label}</span>
                            <span className="visually-hidden">{met ? '(met)' : '(not met)'}</span>
                        </li>
                    );
                })}
            </ul>
        </div>
    );
}

export default PasswordChecklist;