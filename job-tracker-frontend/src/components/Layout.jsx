import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { Briefcase, ChevronRight, LogOut, Moon, Settings, Sun } from 'lucide-react';
import { clearToken } from '../auth/session';
import { useTheme } from '../theme/useTheme';

const NAV_ITEMS = [
    { to: '/dashboard', label: 'Applications', icon: Briefcase },
    { to: '/settings', label: 'Settings', icon: Settings },
];

function Layout() {
    const navigate = useNavigate();
    const location = useLocation();
    const { resolved, setPreference } = useTheme();

    const current = NAV_ITEMS.find((item) => location.pathname.startsWith(item.to));

    const handleLogout = () => {
        clearToken();
        navigate('/login', { replace: true });
    };

    return (
        <div className="shell">
            <aside className="sidebar">
                <div className="brand">
                    <span className="brand-mark">J</span>
                    <span>Job Tracker</span>
                </div>
                <nav className="nav">
                    {NAV_ITEMS.map((item) => (
                        <NavLink
                            key={item.to}
                            to={item.to}
                            className={({ isActive }) => `nav-item${isActive ? ' active' : ''}`}
                        >
                            <item.icon size={18} />
                            <span>{item.label}</span>
                        </NavLink>
                    ))}
                </nav>
                <button type="button" className="nav-item sign-out" onClick={handleLogout}>
                    <LogOut size={18} />
                    <span>Sign out</span>
                </button>
            </aside>

            <div className="main">
                <header className="topbar">
                    <div className="crumbs">
                        <span>Job Tracker</span>
                        <ChevronRight size={14} />
                        <strong>{current ? current.label : ''}</strong>
                    </div>
                    <button
                        type="button"
                        className="icon-btn"
                        onClick={() => setPreference(resolved === 'dark' ? 'light' : 'dark')}
                        aria-label={resolved === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
                        title={resolved === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
                    >
                        {resolved === 'dark' ? <Sun size={18} /> : <Moon size={18} />}
                    </button>
                </header>

                <main className="content">
                    <Outlet />
                </main>

                <footer className="footer">
                    <span>© {new Date().getFullYear()} Job Tracker</span>
                    <span>Built with Spring Boot and React</span>
                </footer>
            </div>
        </div>
    );
}

export default Layout;