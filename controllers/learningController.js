const User = require('../models/User');
const Word = require('../models/Word');
const LearningPath = require('../models/LearningPath');

exports.getLearningPath = async (req, res) => {
    try {
        const paths = await LearningPath.find().populate('words');
        if (paths.length > 0) {
            return res.status(200).json(paths);
        }

        // Safe read-only fallback: keep learning usable when the database has not been seeded.
        return res.status(200).json([{
            _id: 'default-programming-path',
            title: 'The Programming Process',
            description: 'Learn the basics of programming',
            category: 'Programming',
            words: [
                { _id: 'word-algorithm', englishWord: 'Algorithm', definition: 'A process or set of rules.', example: 'We need a better algorithm.', category: 'Programming', difficulty: 'Intermediate' },
                { _id: 'word-array', englishWord: 'Array', definition: 'A data structure holding elements.', example: 'The array contains 10 numbers.', category: 'Data Structures', difficulty: 'Beginner' },
                { _id: 'word-database', englishWord: 'Database', definition: 'A structured set of data.', example: 'MongoDB is a NoSQL database.', category: 'Databases', difficulty: 'Beginner' }
            ],
            steps: [
                { _id: 'default-reading', title: 'Reading', type: 'Reading', xpReward: 30, content: 'Programming is the process of creating instructions that a computer can follow. A program begins with a problem. A developer plans an algorithm, writes code using a programming language, runs the program, and tests the output. Variables store data, loops repeat instructions, and functions organize reusable tasks. When a bug appears, debugging helps find and fix the problem.' },
                { _id: 'default-practice', title: 'Word Practice', type: 'Practice', xpReward: 30 },
                { _id: 'default-review', title: 'Review', type: 'Review', xpReward: 30 },
                { _id: 'default-quiz', title: 'Quiz', type: 'Quiz', xpReward: 50 }
            ]
        }]);
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.completeStep = async (req, res) => {
    try {
        const { userId, stepId, xpReward } = req.body;
        if (!userId || !stepId) {
            return res.status(400).json({ message: 'userId and stepId are required' });
        }

        const user = await User.findById(userId);
        if (!user) return res.status(404).json({ message: 'User not found' });

        const isAlreadyCompleted = user.completedSteps.includes(stepId);
        if (!isAlreadyCompleted) {
            const reward = Math.max(0, Number(xpReward) || 0);
            user.xp = (user.xp || 0) + reward;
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
        if (!userId) return res.status(400).json({ message: 'userId is required' });

        const user = await User.findById(userId);
        if (!user) return res.status(404).json({ message: 'User not found' });

        user.lives = Math.max(0, (user.lives ?? 5) - 1);
        await user.save();

        res.status(200).json({
            message: 'Heart updated',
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
        const path = await LearningPath.findById(req.params.pathId).populate('words');
        if (!path) return res.status(404).json({ message: 'Learning path not found' });
        res.status(200).json({
            pathId: path._id,
            title: path.title,
            steps: path.steps,
            words: path.words
        });
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.getReviewData = async (req, res) => {
    try {
        const path = await LearningPath.findById(req.params.pathId).populate('words');
        if (!path) return res.status(404).json({ message: 'Learning path not found' });
        res.status(200).json(path.words || []);
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};

exports.generateQuiz = async (req, res) => {
    try {
        const words = await Word.aggregate([{ $sample: { size: 10 } }]);
        if (words.length === 0) {
            return res.status(404).json({ message: 'No words available for a quiz' });
        }

        const allDefinitions = words.map(word => word.definition).filter(Boolean);
        const questions = words.map(word => {
            const distractors = allDefinitions
                .filter(definition => definition !== word.definition)
                .sort(() => Math.random() - 0.5)
                .slice(0, 3);
            return {
                word: word.englishWord,
                question: 'Choose the correct definition',
                options: [word.definition, ...distractors].sort(() => Math.random() - 0.5),
                correctAnswer: word.definition
            };
        });

        res.status(200).json(questions);
    } catch (err) {
        res.status(500).json({ message: 'Server error', error: err.message });
    }
};
