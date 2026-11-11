import { useState } from 'react';
import { GripVertical, Undo2 } from 'lucide-react';
import api from '../api/axiosConfig';
import { STATUS_LABELS, formatDate } from '../constants';
import { TRANSITIONS, getStageDateRules } from '../stageDates';

const MAIN_STAGES = ['APPLIED', 'INTERVIEWING', 'OFFER'];
const CLOSING_STAGES = ['REJECTED', 'WITHDRAWN'];

function ApplicationWorkflow({ app, onMoved }) {
    const [dragging, setDragging] = useState(false);
    const [hoverStage, setHoverStage] = useState(null);
    const [pending, setPending] = useState(null); // { stage, label, min } while a move awaits its date
    const [undoPending, setUndoPending] = useState(false);
    const [date, setDate] = useState('');
    const [error, setError] = useState('');
    const [saving, setSaving] = useState(false);

    const history = app.history ?? [];
    const canUndo = history.length > 1;
    const latestEvent = canUndo ? history[history.length - 1] : null;
    const previousEvent = canUndo ? history[history.length - 2] : null;

    const nextStages = TRANSITIONS[app.status] ?? [];
    const isClosed = nextStages.length === 0;
    const busy = Boolean(pending) || undoPending || saving;
    const canMove = !isClosed && !busy;

    // When did the application enter each stage?
    const dateOf = {};
    history.forEach((event) => {
        dateOf[event.status] = event.date;
    });
    if (!dateOf[app.status] && app.statusDate) dateOf[app.status] = app.statusDate;

    // ----- Moving to another stage -----

    const beginMove = (stage) => {
        const rules = getStageDateRules(app.history, app.status, stage);
        setPending({ stage, label: rules.label, min: rules.min });
        setDate(rules.defaultValue);
        setError('');
    };

    const cancelMove = () => {
        setPending(null);
        setError('');
    };

    const confirmMove = async () => {
        if (!pending) return;
        if (!date) {
            setError('Please choose a date');
            return;
        }
        // The calendar already blocks earlier days, but a date can still be typed in by hand
        if (pending.min && date < pending.min) {
            setError(`${pending.label} can’t be earlier than ${formatDate(pending.min)}`);
            return;
        }

        setSaving(true);
        setError('');
        try {
            await api.put(`/applications/${app.id}`, {
                roleTitle: app.roleTitle,
                status: pending.stage,
                statusDate: date,
                notes: app.notes,
                appliedDate: app.appliedDate,
            });
            const movedTo = STATUS_LABELS[pending.stage];
            setPending(null);
            onMoved(`Moved to ${movedTo}`);
        } catch (err) {
            console.error(err);
            setError(err.response?.data?.message ?? 'Could not update the application');
        } finally {
            setSaving(false);
        }
    };

    // ----- Undoing the last move -----

    const beginUndo = () => {
        setUndoPending(true);
        setError('');
    };

    const cancelUndo = () => {
        setUndoPending(false);
        setError('');
    };

    const confirmUndo = async () => {
        setSaving(true);
        setError('');
        try {
            await api.post(`/applications/${app.id}/undo`);
            setUndoPending(false);
            onMoved('Last move undone');
        } catch (err) {
            console.error(err);
            setError(err.response?.data?.message ?? 'Could not undo the last move');
        } finally {
            setSaving(false);
        }
    };

    // ----- Drag and drop -----

    const handleDragStart = (e) => {
        e.dataTransfer.effectAllowed = 'move';
        e.dataTransfer.setData('text/plain', String(app.id));
        setDragging(true);
    };

    const endDrag = () => {
        setDragging(false);
        setHoverStage(null);
    };

    // Calling preventDefault() is what tells the browser "dropping here is allowed"
    const allowDrop = (stage) => (e) => {
        if (!dragging || !nextStages.includes(stage)) return;
        e.preventDefault();
        e.dataTransfer.dropEffect = 'move';
        setHoverStage(stage);
    };

    const leaveStage = (stage) => (e) => {
        if (e.currentTarget.contains(e.relatedTarget)) return;
        setHoverStage((current) => (current === stage ? null : current));
    };

    const dropOnStage = (stage) => (e) => {
        e.preventDefault();
        const isLegal = nextStages.includes(stage);
        endDrag();
        if (isLegal) beginMove(stage);
    };

    // ----- Rendering -----

    const renderStage = (stage) => {
        const isCurrent = app.status === stage;
        const stageDate = dateOf[stage];
        const isLegal = nextStages.includes(stage);

        const classes = ['wf-stage', `wf-${stage}`];
        if (isCurrent) classes.push('current');
        else if (stageDate) classes.push('done');
        else classes.push('upcoming');
        if (dragging && isLegal) classes.push('can-drop');
        if (dragging && !isLegal && !isCurrent) classes.push('no-drop');
        if (hoverStage === stage) classes.push('over');

        return (
            <div
                key={stage}
                role="listitem"
                className={classes.join(' ')}
                onDragOver={allowDrop(stage)}
                onDragLeave={leaveStage(stage)}
                onDrop={dropOnStage(stage)}
            >
                <span className="wf-stage-name">{STATUS_LABELS[stage]}</span>
                <span className="wf-stage-date">{stageDate ? formatDate(stageDate) : 'Not reached'}</span>

                {isCurrent && (
                    <div
                        className={`wf-card${canMove ? ' movable' : ''}`}
                        draggable={canMove}
                        onDragStart={handleDragStart}
                        onDragEnd={endDrag}
                        title={canMove ? 'Drag to the next stage' : undefined}
                    >
                        {canMove && <GripVertical size={14} aria-hidden="true" />}
                        <span>{app.roleTitle}</span>
                    </div>
                )}

                {dragging && isLegal && <span className="wf-drop-hint">Drop to move here</span>}
            </div>
        );
    };

    return (
        <div className="workflow">
            <p className="wf-hint">
                {isClosed
                    ? 'This application is closed, so it can’t be moved any further.'
                    : 'Drag the card to the next stage, or use the buttons below.'}
                {isClosed && canUndo && ' If that was a mistake, you can undo the last move.'}
            </p>

            <div className="wf-board">
                <div className="wf-track" role="list" aria-label="Application stages">
                    {MAIN_STAGES.map(renderStage)}
                </div>
                <div className="wf-close" role="list" aria-label="Closing outcomes">
                    {CLOSING_STAGES.map(renderStage)}
                </div>
            </div>

            {pending && (
                <div className="wf-confirm" role="group" aria-label={`Move to ${STATUS_LABELS[pending.stage]}`}>
                    <h4>Move to {STATUS_LABELS[pending.stage]}</h4>
                    <div className="field-group">
                        <label htmlFor={`wf-date-${app.id}`}>{pending.label}</label>
                        <input
                            id={`wf-date-${app.id}`}
                            type="date"
                            value={date}
                            min={pending.min ?? undefined}
                            onChange={(e) => {
                                setDate(e.target.value);
                                setError('');
                            }}
                            disabled={saving}
                        />
                        {pending.min && (
                            <p className="field-hint">Dates before {formatDate(pending.min)} can’t be selected.</p>
                        )}
                    </div>
                    {error && <div className="error-banner" role="alert">{error}</div>}
                    <div className="wf-confirm-actions">
                        <button type="button" className="btn-secondary" onClick={cancelMove} disabled={saving}>
                            Cancel
                        </button>
                        <button type="button" className="btn-primary" onClick={confirmMove} disabled={saving || !date}>
                            {saving ? 'Saving…' : 'Confirm move'}
                        </button>
                    </div>
                </div>
            )}

            {undoPending && latestEvent && previousEvent && (
                <div className="wf-confirm" role="group" aria-label="Undo last move">
                    <h4>Undo the move to {STATUS_LABELS[latestEvent.status]}?</h4>
                    <p className="field-hint">
                        The {STATUS_LABELS[latestEvent.status]} date ({formatDate(latestEvent.date)}) will be removed,
                        and the application goes back to {STATUS_LABELS[previousEvent.status]}.
                    </p>
                    {error && <div className="error-banner" role="alert">{error}</div>}
                    <div className="wf-confirm-actions">
                        <button type="button" className="btn-secondary" onClick={cancelUndo} disabled={saving}>
                            Cancel
                        </button>
                        <button type="button" className="btn-danger" onClick={confirmUndo} disabled={saving}>
                            {saving ? 'Undoing…' : 'Undo move'}
                        </button>
                    </div>
                </div>
            )}

            {!pending && !undoPending && (
                <div className="wf-actions">
                    {!isClosed && (
                        <>
                            <span>Move to:</span>
                            {nextStages.map((stage) => (
                                <button key={stage} type="button" className="btn-secondary" onClick={() => beginMove(stage)}>
                                    {STATUS_LABELS[stage]}
                                </button>
                            ))}
                        </>
                    )}
                    {canUndo && (
                        <button type="button" className="btn-secondary wf-undo" onClick={beginUndo}>
                            <Undo2 size={14} aria-hidden="true" /> Undo last move
                        </button>
                    )}
                </div>
            )}
        </div>
    );
}

export default ApplicationWorkflow;