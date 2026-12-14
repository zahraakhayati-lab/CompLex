const jwt = require('jsonwebtoken');

// Keep this fallback in sync with authController.js so existing login tokens
// remain valid when JWT_SECRET is not provided in the environment.
const JWT_SECRET = process.env.JWT_SECRET || 'secret_key';

const authMiddleware = (req, res, next) => {
    try {
        const authHeader = req.headers.authorization;

        if (!authHeader || !authHeader.startsWith('Bearer ')) {
            return res.status(401).json({
                message: 'Please log in to access this resource.'
            });
        }

        const token = authHeader.split(' ')[1];

        if (!token) {
            return res.status(401).json({
                message: 'Authentication token is missing.'
            });
        }

        const decoded = jwt.verify(token, JWT_SECRET);
        const userId = decoded.id || decoded.userId;

        if (!userId) {
            return res.status(401).json({
                message: 'Invalid authentication token.'
            });
        }

        // Expose both names for compatibility with existing controllers.
        req.user = {
            id: userId,
            userId: userId
        };

        next();

    } catch (error) {
        if (error.name === 'TokenExpiredError') {
            return res.status(401).json({
                message: 'Your session has expired. Please log in again.'
            });
        }

        return res.status(401).json({
            message: 'Invalid authentication token. Please log in again.'
        });
    }
};

module.exports = authMiddleware;
