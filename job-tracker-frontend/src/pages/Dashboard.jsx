import { useState, useEffect } from 'react';
import api from '../api/axiosConfig';
import ApplicationForm from '../components/ApplicationForm';

function Dashboard() {
    const [applications, setApplications] = useState([]);
    const [companies, setCompanies] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showForm, setShowForm] = useState(false);
    const [editingApp, setEditingApp] = useState(null);

    const fetchApplications = () => {
        return api.get('/applications')
            .then((response) => setApplications(response.data.content))
            .catch((err) => console.error(err));
    };

    const fetchCompanies = () => {
        return api.get('/companies')
            .then((response) => setCompanies(response.data))
            .catch((err) => console.error(err));
    };

    useEffect(() => {
        Promise.all([fetchApplications(), fetchCompanies()])
            .finally(() => setLoading(false));
    }, []);

    const handleDelete = async (id) => {
        if (!window.confirm('Delete this application?')) return;
        try {
            await api.delete(`/applications/${id}`);
            await fetchApplications();
        } catch (err) {
            console.error(err);
        }
    };

    const handleSaved = async () => {
        setShowForm(false);
        setEditingApp(null);
        await fetchApplications();
    };

    const handleCompanyCreated = (newCompany) => {
        setCompanies((prev) => [...prev, newCompany]);
    };

    if (loading) return <div className="page-container">Loading...</div>;

    return (
        <div className="page-container">
            <div className="page-header">
                <h2>Your Job Applications</h2>
                {!showForm && (
                    <button
                        className="btn-primary"
                        style={{ width: 'auto' }}
                        onClick={() => { setEditingApp(null); setShowForm(true); }}
                    >
                        + New Application
                    </button>
                )}
            </div>

            {showForm && (
                <ApplicationForm
                    existingApp={editingApp}
                    companies={companies}
                    onSaved={handleSaved}
                    onCancel={() => { setShowForm(false); setEditingApp(null); }}
                    onCompanyCreated={handleCompanyCreated}
                />
            )}

            {applications.length === 0 ? (
                <div className="empty-state">No applications yet — add your first one above.</div>
            ) : (
                <table className="data-table">
                    <thead>
                    <tr>
                        <th>Company</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th>Applied Date</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {applications.map((app) => (
                        <tr key={app.id}>
                            <td>{app.companyName}</td>
                            <td>{app.roleTitle}</td>
                            <td>
                                    <span className={`status-badge status-${app.status}`}>
                                        {app.status}
                                    </span>
                            </td>
                            <td>{app.appliedDate}</td>
                            <td>
                                <button
                                    className="btn-secondary"
                                    style={{ marginRight: '0.5rem' }}
                                    onClick={() => { setEditingApp(app); setShowForm(true); }}
                                >
                                    Edit
                                </button>
                                <button className="btn-danger" onClick={() => handleDelete(app.id)}>
                                    Delete
                                </button>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}
        </div>
    );
}

export default Dashboard;