import { Link, useNavigate } from 'react-router-dom';
import { clearToken, isSessionValid } from '../auth/session';

function Navbar() {
    const navigate = useNavigate();
    const isLoggedIn = isSessionValid();

    const handleLogout = () => {
        clearToken();
        navigate('/login', { replace: true });
    };

    return (
        <nav className="navbar">
            <Link to="/dashboard">Job Tracker</Link>
            <div className="links">
                {isLoggedIn ? (
                    <>
                        <Link to="/dashboard">Applications</Link>
                        <Link to="/settings">Settings</Link>
                        <button onClick={handleLogout} className="btn-secondary">Logout</button>
                    </>
                ) : (
                    <>
                        <Link to="/login">Login</Link>
                        <Link to="/register">Register</Link>
                    </>
                )}
            </div>
        </nav>
    );
}

export default Navbar;