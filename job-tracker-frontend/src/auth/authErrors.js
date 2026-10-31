// Turns any axios error into one predictable shape for the pages.
export function readAuthError(err) {
    if (!err.response) {
        return {
            status: null,
            message: 'Cannot reach the server. Check your connection and try again.',
            fieldErrors: {},
        };
    }
    const { status, data } = err.response;
    return {
        status,
        message: data?.message || 'Something went wrong. Please try again.',
        fieldErrors: data?.fieldErrors || {},
    };
}