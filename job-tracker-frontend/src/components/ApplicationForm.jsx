import { useState } from 'react';
import api from '../api/axiosConfig';
import { STATUS_LABELS, formatDate } from '../constants';
import { todayISO } from '../stageDates';

const NEW_COMPANY = '__new__';

// Turns an API error into one readable sentence
function readError(err) {
    const data = err.response?.data;
    if (data?.message) return data.message;
    if (data && typeof data === 'object') {
        const messages = Object.values(data).filter((value) => typeof value === 'string');
        if (messages.length > 0) return messages.join('. ');
    }
    return 'Something went wrong. Please try again.';
}

function ApplicationForm({ existingApp, companies, onCompanyCreated, onCancel, onSaved }) {
    const isEdit = Boolean(existingApp);

    const [today] = useState(todayISO);
    const [companyId, setCompanyId] = useState('');
    const [newCompanyName, setNewCompanyName] = useState('');
    const [newCompanyWebsite, setNewCompanyWebsite] = useState('');
    const [roleTitle, setRoleTitle] = useState(existingApp?.roleTitle ?? '');
    const [notes, setNotes] = useState(existingApp?.notes ?? '');
    const [error, setError] = useState('');
    const [saving, setSaving] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        const role = roleTitle.trim();
        if (!role) {
            setError('Please enter the role title');
            return;
        }
        if (!isEdit) {
            if (!companyId) {
                setError('Please choose a company');
                return;
            }
            if (companyId === NEW_COMPANY && !newCompanyName.trim()) {
                setError('Please enter the company name');
                return;
            }
        }

        setSaving(true);
        try {
            if (isEdit) {
                // Status and dates are changed from the board, so they are sent back unchanged here
                await api.put(`/applications/${existingApp.id}`, {
                    roleTitle: role,
                    status: existingApp.status,
                    notes,
                    appliedDate: existingApp.appliedDate,
                });
            } else {
                let targetCompanyId = companyId;
                if (companyId === NEW_COMPANY) {
                    const response = await api.post('/companies', {
                        name: newCompanyName.trim(),
                        website: newCompanyWebsite.trim() || null,
                    });
                    onCompanyCreated(response.data);
                    targetCompanyId = response.data.id;
                }
                await api.post('/applications', {
                    companyId: Number(targetCompanyId),
                    roleTitle: role,
                    status: 'APPLIED',
                    appliedDate: today,
                    notes,
                });
            }
            onSaved();
        } catch (err) {
            console.error(err);
            setError(readError(err));
        } finally {
            setSaving(false);
        }
    };

    return (
        <form onSubmit={handleSubmit} noValidate>
            {error && <div className="error-banner" role="alert">{error}</div>}

            <div className="field-group">
                <label htmlFor="app-company">Company</label>
                {isEdit ? (
                    <input id="app-company" type="text" value={existingApp.companyName} disabled />
                ) : (
                    <select
                        id="app-company"
                        value={companyId}
                        onChange={(e) => setCompanyId(e.target.value)}
                        disabled={saving}
                    >
                        <option value="">Select a company…</option>
                        {companies.map((company) => (
                            <option key={company.id} value={company.id}>{company.name}</option>
                        ))}
                        <option value={NEW_COMPANY}>+ Add a new company…</option>
                    </select>
                )}
            </div>

            {!isEdit && companyId === NEW_COMPANY && (
                <div className="field-group new-company-box">
                    <div className="field-group">
                        <label htmlFor="new-company-name">Company name</label>
                        <input
                            id="new-company-name"
                            type="text"
                            value={newCompanyName}
                            onChange={(e) => setNewCompanyName(e.target.value)}
                            disabled={saving}
                        />
                    </div>
                    <div className="field-group">
                        <label htmlFor="new-company-website">Website (optional)</label>
                        <input
                            id="new-company-website"
                            type="text"
                            value={newCompanyWebsite}
                            onChange={(e) => setNewCompanyWebsite(e.target.value)}
                            placeholder="https://"
                            disabled={saving}
                        />
                    </div>
                </div>
            )}

            <div className="field-group">
                <label htmlFor="app-role">Role</label>
                <input
                    id="app-role"
                    type="text"
                    value={roleTitle}
                    onChange={(e) => setRoleTitle(e.target.value)}
                    disabled={saving}
                />
            </div>

            {isEdit ? (
                <p className="field-hint" style={{ marginBottom: 16 }}>
                    Stage: {STATUS_LABELS[existingApp.status]}. Applied on {formatDate(existingApp.appliedDate)}.
                    To move it to another stage, open its journey (the arrow at the start of the row) and drag the card.
                </p>
            ) : (
                <div className="field-group">
                    <label htmlFor="app-applied">Applied date</label>
                    <input id="app-applied" type="date" value={today} disabled />
                    <p className="field-hint">Set automatically to today’s date.</p>
                </div>
            )}

            <div className="field-group">
                <label htmlFor="app-notes">Notes</label>
                <textarea
                    id="app-notes"
                    rows={4}
                    maxLength={2000}
                    value={notes}
                    onChange={(e) => setNotes(e.target.value)}
                    disabled={saving}
                />
            </div>

            <div className="form-actions">
                <button type="button" className="btn-secondary" onClick={onCancel} disabled={saving}>
                    Cancel
                </button>
                <button type="submit" className="btn-primary" disabled={saving}>
                    {saving ? 'Saving…' : isEdit ? 'Save changes' : 'Add application'}
                </button>
            </div>
        </form>
    );
}

export default ApplicationForm;