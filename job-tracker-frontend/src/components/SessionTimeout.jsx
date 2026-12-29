import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axiosConfig';
import { clearToken, getTokenExpiry, setToken } from '../auth/session';

const IDLE_LIMIT_MS = 15 * 60 * 1000;   // sign out after 15 minutes without activity
const WARNING_MS = 60 * 1000;           // show the countdown for the last 60 seconds
const REFRESH_BEFORE_MS = 5 * 60 * 1000; // renew the token when under 5 minutes remain
const MIN_REFRESH_GAP_MS = 30 * 1000;
const ACTIVITY_EVENTS = ['mousemove', 'mousedown', 'keydown', 'scroll', 'touchstart'];

function SessionTimeout() {
    const navigate = useNavigate();
    const [secondsLeft, setSecondsLeft] = useState(null);
    const lastActivity = useRef(0);
    const warningActive = useRef(false);
    const refreshing = useRef(false);
    const lastRefresh = useRef(0);

    const refreshToken = async () => {
        if (refreshing.current) return;
        refreshing.current = true;
        lastRefresh.current = Date.now();
        try {
            const response = await api.post('/session/refresh');
            setToken(response.data.token);
        } catch (err) {
            console.error(err); // a 401 is handled by the axios interceptor
        } finally {
            refreshing.current = false;
        }
    };

    // Track user activity. While the warning is showing, only the button counts.
    useEffect(() => {
        lastActivity.current = Date.now(); // start the idle timer when the component mounts

        const onActivity = () => {
            if (!warningActive.current) lastActivity.current = Date.now();
        };
        ACTIVITY_EVENTS.forEach((name) => window.addEventListener(name, onActivity, { passive: true }));
        return () => {
            ACTIVITY_EVENTS.forEach((name) => window.removeEventListener(name, onActivity));
        };
    }, []);

    // Check once per second. Comparing timestamps (not counting timers) stays
    // correct even if the laptop sleeps or the tab is throttled in the background.
    useEffect(() => {
        const tick = () => {
            const expiry = getTokenExpiry();
            if (expiry === null) {
                warningActive.current = false;
                setSecondsLeft(null);
                return; // not signed in
            }

            const now = Date.now();
            const idleLeft = IDLE_LIMIT_MS - (now - lastActivity.current);
            const msLeft = Math.min(idleLeft, expiry - now);

            if (msLeft <= 0) {
                clearToken();
                warningActive.current = false;
                setSecondsLeft(null);
                navigate('/login?expired=1', { replace: true });
                return;
            }

            if (msLeft <= WARNING_MS) {
                warningActive.current = true;
                setSecondsLeft(Math.ceil(msLeft / 1000));
                return;
            }

            warningActive.current = false;
            setSecondsLeft(null);

            // Active user whose token is running out: quietly renew it.
            if (expiry - now <= REFRESH_BEFORE_MS && now - lastRefresh.current > MIN_REFRESH_GAP_MS) {
                refreshToken();
            }
        };

        const id = window.setInterval(tick, 1000);
        return () => window.clearInterval(id);
    }, [navigate]);

    const staySignedIn = () => {
        lastActivity.current = Date.now();
        warningActive.current = false;
        setSecondsLeft(null);
        refreshToken();
    };

    const signOutNow = () => {
        clearToken();
        warningActive.current = false;
        setSecondsLeft(null);
        navigate('/login', { replace: true });
    };

    if (secondsLeft === null) return null;

    return (
        <div className="session-overlay" role="alertdialog" aria-modal="true" aria-labelledby="session-title">
            <div className="session-dialog">
                <h3 id="session-title">Are you still there?</h3>
                <p>
                    For your security, you&apos;ll be signed out in <strong>{secondsLeft}</strong>{' '}
                    {secondsLeft === 1 ? 'second' : 'seconds'}.
                </p>
                <div className="session-actions">
                    <button type="button" className="btn-secondary" onClick={signOutNow}>Sign out</button>
                    <button type="button" className="btn-primary" style={{ width: 'auto' }} onClick={staySignedIn}>
                        Stay signed in
                    </button>
                </div>
            </div>
        </div>
    );
}

export default SessionTimeout;