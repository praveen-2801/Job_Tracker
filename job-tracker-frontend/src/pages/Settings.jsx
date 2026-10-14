import { Monitor, Moon, Sun } from 'lucide-react';
import { useTheme } from '../theme/useTheme';

const OPTIONS = [
    { value: 'light', label: 'Light', icon: Sun },
    { value: 'dark', label: 'Dark', icon: Moon },
    { value: 'system', label: 'Automatic', icon: Monitor },
];

function Settings() {
    const { preference, resolved, setPreference } = useTheme();

    return (
        <div className="page-container">
            <div className="page-header">
                <h2>Settings</h2>
            </div>

            <section className="panel section">
                <h2>Appearance</h2>
                <p className="section-sub">
                    {preference === 'system'
                        ? `Automatic follows your device. It is currently ${resolved}.`
                        : `Using the ${preference} theme.`}
                </p>
                <div className="theme-grid" role="group" aria-label="Theme">
                    {OPTIONS.map((option) => (
                        <button
                            key={option.value}
                            type="button"
                            className="theme-tile"
                            aria-pressed={preference === option.value}
                            onClick={() => setPreference(option.value)}
                        >
                            <span className={`preview preview-${option.value}`}>
                                <i />
                                <i />
                            </span>
                            <span className="tile-label">
                                <option.icon size={14} /> {option.label}
                            </span>
                        </button>
                    ))}
                </div>
            </section>
        </div>
    );
}

export default Settings;