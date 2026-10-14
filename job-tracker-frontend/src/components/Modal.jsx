import { useCallback, useEffect, useState } from 'react';
import PropTypes from 'prop-types';
import { X } from 'lucide-react';

const CLOSE_MS = 180; // keep in sync with the .is-closing animation in index.css

/**
 * A sheet-style dialog. `children` is a function that receives `close`,
 * so buttons inside can close the dialog with the exit animation.
 */
function Modal({ title, onClose, children }) {
    const [closing, setClosing] = useState(false);

    const close = useCallback(() => {
        if (closing) return;
        setClosing(true);
        window.setTimeout(onClose, CLOSE_MS);
    }, [closing, onClose]);

    useEffect(() => {
        const onKeyDown = (event) => {
            if (event.key === 'Escape') close();
        };
        document.addEventListener('keydown', onKeyDown);
        return () => document.removeEventListener('keydown', onKeyDown);
    }, [close]);

    return (
        <div className={`modal-backdrop${closing ? ' is-closing' : ''}`} onMouseDown={close}>
            <div
                className={`modal${closing ? ' is-closing' : ''}`}
                role="dialog"
                aria-modal="true"
                aria-label={title}
                onMouseDown={(event) => event.stopPropagation()}
            >
                <div className="modal-header">
                    <h2>{title}</h2>
                    <button type="button" className="icon-btn" onClick={close} aria-label="Close">
                        <X size={18} />
                    </button>
                </div>
                {children(close)}
            </div>
        </div>
    );
}

Modal.propTypes = {
    title: PropTypes.string.isRequired,
    onClose: PropTypes.func.isRequired,
    children: PropTypes.func.isRequired,
};

export default Modal;