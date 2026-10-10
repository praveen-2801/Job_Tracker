import { Navigate } from 'react-router-dom';
import PropTypes from 'prop-types';
import { isSessionValid } from '../auth/session';

function ProtectedRoute({ children }) {
    if (!isSessionValid()) {
        return <Navigate to="/login" replace />;
    }
    return children;
}

ProtectedRoute.propTypes = {
    children: PropTypes.node.isRequired,
};

export default ProtectedRoute;