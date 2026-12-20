const User = require('../models/User');
const CompetitionQuestion = require('../models/CompetitionQuestion');

exports.getCompetitionQuestions = async (req, res) => {
    try {
        const questions = await CompetitionQuestion.aggregate([{ $sample: { size: 10 } }]);
        if (questions.length === 0) {
            return res.status(404).json({ message: 'No questions available for competition' });
        }
        res.status(200).json(questions);
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.submitCompetitionResult = async (req, res) => {
    try {
        const { userId, score, xpEarned } = req.body;
        const user = await User.findById(userId);
        if (!user) return res.status(404).json({ message: 'User not found' });

        let isNewBest = false;
        if (score > (user.bestCompetitionScore || 0)) {
            user.bestCompetitionScore = score;
            isNewBest = true;
        }

        if (xpEarned) {
            user.xp += xpEarned;
            user.level = Math.max(1, Math.floor(user.xp / 100) + 1);
        }

        await user.save();

        res.status(200).json({ 
            message: 'Competition result submitted',
            isNewBest,
            bestScore: user.bestCompetitionScore,
            totalXp: user.xp,
            level: user.level
        });
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};