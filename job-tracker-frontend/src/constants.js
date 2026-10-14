export const STATUS_LABELS = {
    APPLIED: 'Applied',
    INTERVIEWING: 'Interviewing',
    OFFER: 'Offer',
    REJECTED: 'Rejected',
    WITHDRAWN: 'Withdrawn',
};

// Mirrors JobApplication.canTransitionTo() on the backend.
export const ALLOWED_TRANSITIONS = {
    APPLIED: ['INTERVIEWING', 'REJECTED', 'WITHDRAWN'],
    INTERVIEWING: ['OFFER', 'REJECTED', 'WITHDRAWN'],
    OFFER: ['WITHDRAWN'],
    REJECTED: [],
    WITHDRAWN: [],
};

export function formatDate(value) {
    if (!value) return '—';
    return new Date(`${value}T00:00:00`).toLocaleDateString(undefined, {
        day: 'numeric',
        month: 'short',
        year: 'numeric',
    });
}