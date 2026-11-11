import { formatDate } from '../constants';
import { EVENT_LABELS } from '../stageDates';

function ApplicationJourney({ history }) {
    if (!history || history.length === 0) {
        return <p className="muted">No history recorded yet.</p>;
    }

    return (
        <ol className="journey" aria-label="Application journey">
            {history.map((event, index) => {
                const isCurrent = index === history.length - 1;
                return (
                    <li
                        key={`${event.status}-${event.date}-${index}`}
                        className={`journey-step${isCurrent ? ' current' : ''}`}
                    >
                        <span className={`journey-dot status-${event.status}`} aria-hidden="true" />
                        <div>
                            <span className="journey-title">
                                {EVENT_LABELS[event.status] ?? event.status}
                                {isCurrent && <span className="journey-now">Current</span>}
                            </span>
                            <span className="journey-date">{formatDate(event.date)}</span>
                        </div>
                    </li>
                );
            })}
        </ol>
    );
}

export default ApplicationJourney;