import { useState } from 'react';
import PropTypes from 'prop-types';
import api from '../api/axiosConfig';

const STATUS_LABELS = {
    APPLIED: 'Applied',
    INTERVIEWING: 'Interviewing',
    OFFER: 'Offer',
    REJECTED: 'Rejected',
    WITHDRAWN: 'Withdrawn',
};

// Mirrors JobApplication.canTransitionTo() on the backend.
const ALLOWED_TRANSITIONS = {
    APPLIED: ['INTERVIEWING', 'REJECTED', 'WITHDRAWN'],
    INTERVIEWING: ['OFFER', 'REJECTED', 'WITHDRAWN'],
    OFFER: ['WITHDRAWN'],
    REJECTED: [],
    WITHDRAWN: [],
};

function ApplicationForm({ existingApp = null, companies, onSaved, onCancel, onCompanyCreated }) {
    const isEdit = Boolean(existingApp);

    const [companyId, setCompanyId] = useState('');
    const [isNewCompany, setIsNewCompany] = useState(false);
    const [newCompanyName, setNewCompanyName] = useState('');
    const [newCompanyWebsite, setNewCompanyWebsite] = useState('');
    const [companyError, setCompanyError] = useState('');
    const [creatingCompany, setCreatingCompany] = useState(false);

    const [roleTitle, setRoleTitle] = useState(existingApp?.roleTitle ?? '');
    const [status, setStatus] = useState(existingApp?.status ?? 'APPLIED');
    const [appliedDate, setAppliedDate] = useState(existingApp?.appliedDate ?? '');
    const [notes, setNotes] = useState(existingApp?.notes ?? '');
    const [error, setError] = useState('');
    const [saving, setSaving] = useState(false);

    // Workflow: edits can only move forward along allowed transitions.
    const nextStatuses = isEdit ? (ALLOWED_TRANSITIONS[existingApp.status] ?? []) : [];
    const statusOptions = isEdit ? [existingApp.status, ...nextStatuses] : ['APPLIED'];
    const isClosed = isEdit && nextStatuses.length === 0;

    let statusHint = 'New applications always start as Applied.';
    if (isEdit && isClosed) {
        statusHint = "This application is closed, so its status can't change.";
    } else if (isEdit) {
        statusHint = `Next steps: ${nextStatuses.map((s) => STATUS_LABELS[s]).join(', ')}.`;
    }

    const handleCompanySelectChange = (e) => {
        const value = e.target.value;
        if (value === 'NEW') {
            setIsNewCompany(true);
            setCompanyId('');
        } else {
            setIsNewCompany(false);
            setCompanyId(value);
        }
    };

    const handleCreateCompany = async () => {
        setCompanyError('');
        if (!newCompanyName.trim()) {
            setCompanyError('Company name is required');
            return;
        }
        setCreatingCompany(true);
        try {
            const response = await api.post('/companies', {
                name: newCompanyName,
                website: newCompanyWebsite,
            });
            const created = response.data;
            onCompanyCreated(created);
            setCompanyId(String(created.id));
            setIsNewCompany(false);
            setNewCompanyName('');
            setNewCompanyWebsite('');
        } catch (err) {
            console.error(err);
            setCompanyError('Could not create company. Please try again.');
        } finally {
            setCreatingCompany(false);
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        if (!isEdit && !companyId) {
            setError('Please select a company, or add a new one first');
            return;
        }

        setSaving(true);
        try {
            const details = { roleTitle, status, appliedDate, notes };
            if (isEdit) {
                // No companyId on edit: the company is fixed once created.
                await api.put(`/applications/${existingApp.id}`, details);
            } else {
                await api.post('/applications', { companyId: Number(companyId), ...details });
            }
            await onSaved();
        } catch (err) {
            console.error(err);
            setError(err.response?.data?.message || 'Could not save application');
        } finally {
            setSaving(false);
        }
    };

    return (
        <form onSubmit={handleSubmit} className="form-container">
            <h3>{isEdit ? 'Edit Application' : 'New Application'}</h3>
            {error && <div className="error-banner">{error}</div>}

            <div className="field-group">
                <label htmlFor="company">Company</label>
                {isEdit ? (
                    <>
                        <input id="company" type="text" value={existingApp.companyName} disabled readOnly />
                        <p className="field-hint">
                            The company can&apos;t be changed after an application is created. Add a new
                            application to apply to a different company.
                        </p>
                    </>
                ) : !isNewCompany ? (
                    <select id="company" value={companyId} onChange={handleCompanySelectChange} required>
                        <option value="">Select company</option>
                        {companies.map((c) => (
                            <option key={c.id} value={c.id}>{c.name}</option>
                        ))}
                        <option value="NEW">+ Add new company</option>
                    </select>
                ) : (
                    <div className="new-company-box">
                        {companyError && <div className="error-banner">{companyError}</div>}
                        <input
                            type="text"
                            placeholder="New company name"
                            value={newCompanyName}
                            onChange={(e) => setNewCompanyName(e.target.value)}
                            style={{ marginBottom: '0.5rem' }}
                        />
                        <input
                            type="text"
                            placeholder="Website (optional)"
                            value={newCompanyWebsite}
                            onChange={(e) => setNewCompanyWebsite(e.target.value)}
                            style={{ marginBottom: '0.5rem' }}
                        />
                        <div style={{ display: 'flex', gap: '0.5rem' }}>
                            <button type="button" className="btn-primary" style={{ width: 'auto' }}
                                    onClick={handleCreateCompany} disabled={creatingCompany}>
                                {creatingCompany ? 'Creating...' : 'Create Company'}
                            </button>
                            <button type="button" className="btn-secondary"
                                    onClick={() => { setIsNewCompany(false); setCompanyError(''); }}>
                                Cancel
                            </button>
                        </div>
                    </div>
                )}
            </div>

            <div className="field-group">
                <label htmlFor="roleTitle">Role title</label>
                <input id="roleTitle" type="text" value={roleTitle}
                       onChange={(e) => setRoleTitle(e.target.value)} required />
            </div>

            <div className="field-group">
                <label htmlFor="status">Status</label>
                <select id="status" value={status} onChange={(e) => setStatus(e.target.value)}
                        disabled={!isEdit || isClosed}>
                    {statusOptions.map((s) => (
                        <option key={s} value={s}>{STATUS_LABELS[s]}</option>
                    ))}
                </select>
                <p className="field-hint">{statusHint}</p>
            </div>

            <div className="field-group">
                <label htmlFor="appliedDate">Applied date</label>
                <input id="appliedDate" type="date" value={appliedDate}
                       onChange={(e) => setAppliedDate(e.target.value)} required />
            </div>

            <div className="field-group">
                <label htmlFor="notes">Notes</label>
                <textarea id="notes" value={notes} onChange={(e) => setNotes(e.target.value)} rows={3} />
            </div>

            <div style={{ display: 'flex', gap: '0.6rem' }}>
                <button type="submit" className="btn-primary" style={{ width: 'auto' }} disabled={saving}>
                    {saving ? 'Saving...' : isEdit ? 'Save changes' : 'Add application'}
                </button>
                <button type="button" className="btn-secondary" onClick={onCancel} disabled={saving}>
                    Cancel
                </button>
            </div>
        </form>
    );
}

ApplicationForm.propTypes = {
    existingApp: PropTypes.shape({
        id: PropTypes.number,
        companyName: PropTypes.string,
        roleTitle: PropTypes.string,
        status: PropTypes.string,
        appliedDate: PropTypes.string,
        notes: PropTypes.string,
    }),
    companies: PropTypes.arrayOf(
        PropTypes.shape({ id: PropTypes.number, name: PropTypes.string })
    ).isRequired,
    onSaved: PropTypes.func.isRequired,
    onCancel: PropTypes.func.isRequired,
    onCompanyCreated: PropTypes.func.isRequired,
};

export default ApplicationForm;