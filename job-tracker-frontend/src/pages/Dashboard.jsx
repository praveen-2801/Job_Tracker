import { Fragment, useEffect, useState } from 'react';
import { ChevronDown, ChevronLeft, ChevronRight, Pencil, Plus, Trash2 } from 'lucide-react';
import api from '../api/axiosConfig';
import ApplicationForm from '../components/ApplicationForm';
import ApplicationWorkflow from '../components/ApplicationWorkflow';
import Modal from '../components/Modal';
import { STATUS_LABELS, formatDate } from '../constants';

const FILTERS = ['ALL', ...Object.keys(STATUS_LABELS)];
const PAGE_SIZE = 10;

function Dashboard() {
    const [applications, setApplications] = useState([]);
    const [companies, setCompanies] = useState([]);
    const [loading, setLoading] = useState(true);
    const [statusFilter, setStatusFilter] = useState('ALL');
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(1);
    const [reloadKey, setReloadKey] = useState(0);
    const [formState, setFormState] = useState(null); // { app: <application, or null for a new one> }
    const [pendingDelete, setPendingDelete] = useState(null);
    const [expandedId, setExpandedId] = useState(null); // application whose journey is open
    const [toast, setToast] = useState('');

    useEffect(() => {
        let ignore = false;
        const params = { page, size: PAGE_SIZE, sort: 'appliedDate,desc' };
        if (statusFilter !== 'ALL') params.status = statusFilter;

        api.get('/applications', { params })
            .then((response) => {
                if (ignore) return;
                setApplications(response.data.content);
                setTotalPages(response.data.totalPages ?? response.data.page?.totalPages ?? 1);
            })
            .catch((err) => console.error(err))
            .finally(() => {
                if (!ignore) setLoading(false);
            });

        return () => { ignore = true; };
    }, [page, statusFilter, reloadKey]);

    useEffect(() => {
        api.get('/companies')
            .then((response) => setCompanies(response.data))
            .catch((err) => console.error(err));
    }, []);

    const showToast = (message) => {
        setToast(message);
        window.setTimeout(() => setToast(''), 2600);
    };

    const reload = () => setReloadKey((key) => key + 1);

    const changeFilter = (value) => {
        setStatusFilter(value);
        setPage(0);
    };

    const confirmDelete = async (close) => {
        try {
            await api.delete(`/applications/${pendingDelete.id}`);
            close();
            if (applications.length === 1 && page > 0) setPage(page - 1);
            else reload();
            showToast('Application deleted');
        } catch (err) {
            console.error(err);
            close();
            showToast('Could not delete the application');
        }
    };

    if (loading) {
        return <div className="page-container"><p className="muted">Loading…</p></div>;
    }

    const isFiltered = statusFilter !== 'ALL';

    return (
        <div className="page-container">
            <div className="page-header">
                <div>
                    <h2>Applications</h2>
                    <p className="page-sub">Everything you&apos;ve applied for, in one place.</p>
                </div>
                <button type="button" className="btn-primary" onClick={() => setFormState({ app: null })}>
                    <Plus size={16} /> New application
                </button>
            </div>

            <div className="toolbar">
                <div className="segmented" role="group" aria-label="Filter by status">
                    {FILTERS.map((value) => (
                        <button
                            key={value}
                            type="button"
                            className="seg-item"
                            aria-pressed={statusFilter === value}
                            onClick={() => changeFilter(value)}
                        >
                            {value === 'ALL' ? 'All' : STATUS_LABELS[value]}
                        </button>
                    ))}
                </div>
            </div>

            {applications.length === 0 ? (
                <div className="empty-state">
                    <h3>{isFiltered ? 'Nothing here' : 'No applications yet'}</h3>
                    <p>
                        {isFiltered
                            ? `You have no ${STATUS_LABELS[statusFilter].toLowerCase()} applications.`
                            : 'Add your first application to start tracking.'}
                    </p>
                    {!isFiltered && (
                        <button type="button" className="btn-primary" onClick={() => setFormState({ app: null })}>
                            <Plus size={16} /> Add application
                        </button>
                    )}
                </div>
            ) : (
                <table className="data-table">
                    <thead>
                    <tr>
                        <th className="expand-col" aria-label="Journey" />
                        <th>Company</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th>Applied</th>
                        <th aria-label="Actions" />
                    </tr>
                    </thead>
                    <tbody>
                    {applications.map((app) => {
                        const isOpen = expandedId === app.id;
                        return (
                            <Fragment key={app.id}>
                                <tr>
                                    <td className="expand-col">
                                        <button
                                            type="button"
                                            className="icon-btn"
                                            aria-expanded={isOpen}
                                            aria-controls={`journey-${app.id}`}
                                            aria-label={`${isOpen ? 'Hide' : 'Show'} journey for ${app.roleTitle}`}
                                            title="Journey"
                                            onClick={() => setExpandedId(isOpen ? null : app.id)}
                                        >
                                            {isOpen ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
                                        </button>
                                    </td>
                                    <td>
                                        <div className="cell-company">
                                            <span className="co-mark">{app.companyName?.charAt(0).toUpperCase()}</span>
                                            {app.companyName}
                                        </div>
                                    </td>
                                    <td>{app.roleTitle}</td>
                                    <td>
                                        <span className={`status-badge status-${app.status}`}>
                                            {STATUS_LABELS[app.status] ?? app.status}
                                        </span>
                                    </td>
                                    <td>{formatDate(app.appliedDate)}</td>
                                    <td>
                                        <div className="row-actions">
                                            <button
                                                type="button"
                                                className="icon-btn"
                                                aria-label={`Edit ${app.roleTitle}`}
                                                title="Edit"
                                                onClick={() => setFormState({ app })}
                                            >
                                                <Pencil size={16} />
                                            </button>
                                            <button
                                                type="button"
                                                className="icon-btn danger"
                                                aria-label={`Delete ${app.roleTitle}`}
                                                title="Delete"
                                                onClick={() => setPendingDelete(app)}
                                            >
                                                <Trash2 size={16} />
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                                {isOpen && (
                                    <tr className="journey-row" id={`journey-${app.id}`}>
                                        <td colSpan={6}>
                                            <ApplicationWorkflow
                                                app={app}
                                                onMoved={(message) => {
                                                    reload();
                                                    showToast(message);
                                                }}
                                            />
                                        </td>
                                    </tr>
                                )}
                            </Fragment>
                        );
                    })}
                    </tbody>
                </table>
            )}

            {totalPages > 1 && (
                <div className="pager">
                    <button
                        type="button"
                        className="icon-btn"
                        aria-label="Previous page"
                        disabled={page === 0}
                        onClick={() => setPage(page - 1)}
                    >
                        <ChevronLeft size={18} />
                    </button>
                    <span>Page {page + 1} of {totalPages}</span>
                    <button
                        type="button"
                        className="icon-btn"
                        aria-label="Next page"
                        disabled={page + 1 >= totalPages}
                        onClick={() => setPage(page + 1)}
                    >
                        <ChevronRight size={18} />
                    </button>
                </div>
            )}

            {formState && (
                <Modal
                    title={formState.app ? 'Edit application' : 'New application'}
                    onClose={() => setFormState(null)}
                >
                    {(close) => (
                        <ApplicationForm
                            existingApp={formState.app}
                            companies={companies}
                            onCompanyCreated={(company) =>
                                setCompanies((prev) =>
                                    prev.some((c) => c.id === company.id)
                                        ? prev
                                        : [...prev, company].sort((a, b) => a.name.localeCompare(b.name))
                                )
                            }
                            onCancel={close}
                            onSaved={() => {
                                close();
                                reload();
                                showToast(formState.app ? 'Changes saved' : 'Application added');
                            }}
                        />
                    )}
                </Modal>
            )}

            {pendingDelete && (
                <Modal title="Delete application?" onClose={() => setPendingDelete(null)}>
                    {(close) => (
                        <>
                            <p className="muted">
                                This permanently removes {pendingDelete.roleTitle} at {pendingDelete.companyName}, along with its journey and any interview rounds.
                            </p>
                            <div className="modal-actions">
                                <button type="button" className="btn-secondary" onClick={close}>Cancel</button>
                                <button type="button" className="btn-danger" onClick={() => confirmDelete(close)}>
                                    Delete
                                </button>
                            </div>
                        </>
                    )}
                </Modal>
            )}

            {toast && <div className="toast" role="status">{toast}</div>}
        </div>
    );
}

export default Dashboard;