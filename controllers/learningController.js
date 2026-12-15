const User = require('../models/User');
const Word = require('../models/Word');
const LearningPath = require('../models/LearningPath');

exports.getLearningPath = async (req, res) => {
    try {
        const paths = await LearningPath.find().populate('words');
        res.status(200).json(paths);
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.completeStep = async (req, res) => {
    try {
        const { userId, stepId, xpReward } = req.body;
        const user = await User.findById(userId);
        if (!user) return res.status(404).json({ message: 'User not found' });

        const isAlreadyCompleted = user.completedSteps.includes(stepId);
        if (!isAlreadyCompleted) {
            user.xp += xpReward;
            user.level = Math.max(1, Math.floor(user.xp / 100) + 1);
            user.completedSteps.push(stepId);
        }

        await user.save();

        res.status(200).json({
            message: 'Step completed successfully',
            xp: user.xp,
            level: user.level,
            lives: user.lives,
            completedSteps: user.completedSteps
        });
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.loseHeart = async (req, res) => { /* ... */ };
exports.getReadingQuiz = async (req, res) => { /* ... */ };
exports.getReviewData = async (req, res) => { /* ... */ };
exports.generateQuiz = async (req, res) => { /* ... */ };