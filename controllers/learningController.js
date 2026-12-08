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

exports.loseHeart = async (req, res) => {
    try {
        const { userId } = req.body;
        const user = await User.findById(userId);
        if (!user) return res.status(404).json({ message: 'User not found' });

        user.lives = Math.max(0, user.lives - 1);
        await user.save();

        res.status(200).json({
            message: 'Heart lost',
            xp: user.xp,
            level: user.level,
            lives: user.lives,
            completedSteps: user.completedSteps
        });
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.getReadingQuiz = async (req, res) => {
    try {
        const { pathId } = req.params;
        const path = await LearningPath.findById(pathId);
        if (!path) return res.status(404).json({ message: 'Path not found' });

        const quizStep = path.steps.find(step => step.type === 'ReadingQuiz');
        if (!quizStep) return res.status(404).json({ message: 'Reading Quiz not found' });

        res.status(200).json({
            title: quizStep.title,
            xpReward: quizStep.xpReward,
            questions: quizStep.quiz
        });
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.getReviewData = async (req, res) => {
    try {
        const { pathId } = req.params;
        const path = await LearningPath.findById(pathId).populate('words');
        if (!path) return res.status(404).json({ message: 'Path not found' });

        const words = path.words.map(w => ({ id: w._id, text: w.englishWord }));
        const meanings = path.words.map(w => ({ id: w._id, text: w.definition }));

        res.status(200).json({
            words: words.sort(() => Math.random() - 0.5),
            meanings: meanings.sort(() => Math.random() - 0.5)
        });
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.generateQuiz = async (req, res) => {
    try {
        const randomWord = await Word.aggregate([{ $sample: { size: 1 } }]);
        const correctWord = randomWord[0];

        const wrongOptions = await Word.aggregate([
            { $match: { _id: { $ne: correctWord._id } } },
            { $sample: { size: 3 } }
        ]);

        let options = [correctWord.englishWord, ...wrongOptions.map(w => w.englishWord)].sort(() => Math.random() - 0.5);

        res.status(200).json({
            question: `Which word means... "${correctWord.definition}"`,
            correctAnswer: correctWord.englishWord,
            options: options
        });
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};