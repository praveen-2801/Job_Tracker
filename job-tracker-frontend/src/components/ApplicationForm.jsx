import { useState } from 'react';
import PropTypes from 'prop-types';
import api from '../api/axiosConfig';

function ApplicationForm({ existingApp, companies, onSaved, onCancel, onCompanyCreated }) {
    const [companyId, setCompanyId] = useState(existingApp ? String(existingApp.companyId) : '');
    const [isNewCompany, setIsNewCompany] = useState(false);
    const [newCompanyName, setNewCompanyName] = useState('');
    const [newCompanyWebsite, setNewCompanyWebsite] = useState('');
    const [companyError, setCompanyError] = useState('');
    const [creatingCompany, setCreatingCompany] = useState(false);

    const [roleTitle, setRoleTitle] = useState(existingApp ? existingApp.roleTitle : '');
    const [status, setStatus] = useState(existingApp ? existingApp.status : 'APPLIED');
    const [appliedDate, setAppliedDate] = useState(existingApp ? existingApp.appliedDate : '');
    const [notes, setNotes] = useState(existingApp ? existingApp.notes || '' : '');
    const [error, setError] = useState('');
    const [saving, setSaving] = useState(false);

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
            setCompanyError('Could not create company — please try again');
        } finally {
            setCreatingCompany(false);
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        if (!companyId) {
            setError('Please select a company, or add a new one first');
            return;
        }

        setSaving(true);
        try {
            const payload = {
                companyId: Number(companyId),
                roleTitle,
                status,
                appliedDate,
                notes,
            };

            if (existingApp) {
                await api.put(`/applications/${existingApp.id}`, payload);
            } else {
                await api.post('/applications', payload);
            }

            await onSaved();
        } catch (err) {
            console.error(err);
            if (err.response?.status === 409) {
                setError(err.response.data.message || 'Invalid status change');
            } else {
                setError('Could not save application');
            }
        } finally {
            setSaving(false);
        }
    };

    return (
        <form onSubmit={handleSubmit} className="form-container">
            <h3>{existingApp ? 'Edit Application' : 'New Application'}</h3>
            {error && <div className="error-banner">{error}</div>}

            <div className="field-group">
                <label>Company</label>
                {!isNewCompany ? (
                    <select value={companyId} onChange={handleCompanySelectChange} required>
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
                            <button
                                type="button"
                                className="btn-primary"
                                style={{ width: 'auto' }}
                                onClick={handleCreateCompany}
                                disabled={creatingCompany}
                            >
                                {creatingCompany ? 'Creating...' : 'Create Company'}
                            </button>
                            <button
                                type="button"
                                className="btn-secondary"
                                onClick={() => { setIsNewCompany(false); setCompanyError(''); }}
                            >
                                Cancel
                            </button>
                        </div>
                    </div>
                )}
            </div>

            <div className="field-group">
                <label>Role title</label>
                <input type="text" value={roleTitle}
                       onChange={(e) => setRoleTitle(e.target.value)} required />
            </div>

            <div className="field-group">
                <label>Status</label>
                <select value={status} onChange={(e) => setStatus(e.target.value)}>
                    <option value="APPLIED">Applied</option>
                    <option value="INTERVIEWING">Interviewing</option>
                    <option value="OFFER">Offer</option>
                    <option value="REJECTED">Rejected</option>
                    <option value="WITHDRAWN">Withdrawn</option>
                </select>
            </div>

            <div className="field-group">
                <label>Applied date</label>
                <input type="date" value={appliedDate}
                       onChange={(e) => setAppliedDate(e.target.value)} required />
            </div>

            <div className="field-group">
                <label>Notes</label>
                <textarea value={notes} onChange={(e) => setNotes(e.target.value)} rows={3} />
            </div>

            <div style={{ display: 'flex', gap: '0.6rem' }}>
                <button type="submit" className="btn-primary" style={{ width: 'auto' }} disabled={saving}>
                    {saving ? 'Saving...' : 'Save'}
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
        companyId: PropTypes.oneOfType([PropTypes.number, PropTypes.string]),
        roleTitle: PropTypes.string,
        status: PropTypes.string,
        appliedDate: PropTypes.string,
        notes: PropTypes.string,
    }),
    companies: PropTypes.arrayOf(
        PropTypes.shape({
            id: PropTypes.number,
            name: PropTypes.string,
        })
    ).isRequired,
    onSaved: PropTypes.func.isRequired,
    onCancel: PropTypes.func.isRequired,
    onCompanyCreated: PropTypes.func.isRequired,
};

ApplicationForm.defaultProps = {
    existingApp: null,
};

export default ApplicationForm;