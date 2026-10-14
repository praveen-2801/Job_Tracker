import { useEffect, useState } from 'react';
import PropTypes from 'prop-types';
import { ThemeContext } from './useTheme';

const STORAGE_KEY = 'theme-preference';
const DARK_QUERY = '(prefers-color-scheme: dark)';

function readPreference() {
    try {
        return localStorage.getItem(STORAGE_KEY) || 'system';
    } catch {
        return 'system';
    }
}

function ThemeProvider({ children }) {
    // preference: 'light' | 'dark' | 'system'
    const [preference, setPreferenceState] = useState(readPreference);
    const [systemDark, setSystemDark] = useState(() => window.matchMedia(DARK_QUERY).matches);

    // Follow the operating system while the preference is "system".
    useEffect(() => {
        const media = window.matchMedia(DARK_QUERY);
        const onChange = (event) => setSystemDark(event.matches);
        media.addEventListener('change', onChange);
        return () => media.removeEventListener('change', onChange);
    }, []);

    const resolved = preference === 'system' ? (systemDark ? 'dark' : 'light') : preference;

    useEffect(() => {
        document.documentElement.setAttribute('data-theme', resolved);
    }, [resolved]);

    const setPreference = (value) => {
        // The class turns on color transitions just for the moment of the switch.
        const root = document.documentElement;
        root.classList.add('theme-transition');
        window.setTimeout(() => root.classList.remove('theme-transition'), 450);

        setPreferenceState(value);
        try {
            localStorage.setItem(STORAGE_KEY, value);
        } catch {
            /* storage unavailable: the choice still applies for this visit */
        }
    };

    return (
        <ThemeContext.Provider value={{ preference, resolved, setPreference }}>
            {children}
        </ThemeContext.Provider>
    );
}

ThemeProvider.propTypes = {
    children: PropTypes.node.isRequired,
};

export default ThemeProvider;