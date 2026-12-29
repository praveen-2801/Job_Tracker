// Label for the date field, based on the stage being saved
export const DATE_LABELS = {
    APPLIED: 'Applied date',
    INTERVIEWING: 'Interview date',
    OFFER: 'Offer date',
    REJECTED: 'Rejection date',
    WITHDRAWN: 'Withdrawal date',
};

// Wording used in the journey timeline
export const EVENT_LABELS = {
    APPLIED: 'Applied',
    INTERVIEWING: 'Interview',
    OFFER: 'Offer received',
    REJECTED: 'Rejected',
    WITHDRAWN: 'Withdrawn',
};

// Which stages an application can move to from each stage.
// This mirrors the backend rule (the server has the final say).
export const TRANSITIONS = {
    APPLIED: ['INTERVIEWING', 'REJECTED', 'WITHDRAWN'],
    INTERVIEWING: ['OFFER', 'REJECTED', 'WITHDRAWN'],
    OFFER: ['WITHDRAWN'],
    REJECTED: [],
    WITHDRAWN: [],
};

// Today as YYYY-MM-DD in the user's LOCAL time zone.
// (toISOString() uses UTC, which can give yesterday's date in the early hours in India.)
export function todayISO() {
    const d = new Date();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${month}-${day}`;
}

// Rules for the date field when saving a stage.
//   history: the application's journey [{status, date}], oldest first (empty for a new application)
//   currentStatus: the application's saved status (null for a new application)
//   selectedStatus: the stage being moved to
// Returns { label, min, defaultValue }. Days before `min` are not selectable in the date picker.
export function getStageDateRules(history, currentStatus, selectedStatus) {
    const events = history ?? [];
    const latest = events.length > 0 ? events[events.length - 1] : null;
    const label = DATE_LABELS[selectedStatus] ?? 'Date';

    if (!currentStatus) {
        return { label, min: null, defaultValue: todayISO() };
    }

    if (selectedStatus !== currentStatus) {
        // Moving to a new stage: it can't be earlier than the current stage
        const min = latest ? latest.date : null;
        const today = todayISO();
        return { label, min, defaultValue: min && min > today ? min : today };
    }

    // Same stage: correcting its date can't go earlier than the stage before it
    const previous = events.length > 1 ? events[events.length - 2] : null;
    return {
        label,
        min: previous ? previous.date : null,
        defaultValue: latest ? latest.date : todayISO(),
    };
}