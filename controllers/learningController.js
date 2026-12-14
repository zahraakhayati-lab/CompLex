const User = require('../models/User');
const Word = require('../models/Word');
const LearningPath = require('../models/LearningPath');

const DEFAULT_READING_CONTENT = "Every computer program begins with a problem to solve. Before writing code, a developer needs to understand what the program should do, who will use it, and what result it should produce. A clear description of the problem prevents confusion later. Developers often write down the requirements and divide a large task into smaller, manageable parts.\n\nThe next step is planning. A developer identifies the input (the information a program receives) and the output (the result it produces). Then the developer designs an algorithm: an ordered set of instructions for solving the problem. An algorithm can be written in plain language, drawn as a flowchart, or described with pseudocode. Pseudocode explains the logic without depending on the exact syntax of a programming language.\n\nAfter planning comes implementation. The developer translates the algorithm into code using a programming language. The language has rules called syntax. Variables store information, such as a user's name or a number. Data structures, such as arrays, keep related values together. Conditions let a program make decisions, while loops repeat instructions. Functions group reusable instructions into named blocks and make a program easier to understand.\n\nWriting code is only part of the process. The program must be run and tested. Input is provided, the output is checked, and the developer compares the actual result with the expected result. A mistake in a program is called a bug. Debugging is the process of finding the cause of a bug and correcting it. Developers may test one small part at a time, read error messages, and try different inputs to discover problems.\n\nFinally, the developer improves the program. Code can be reorganized to make it clearer, repeated logic can be moved into functions, and tests can be run again to make sure that changes have not caused new bugs. This cycle of understanding, planning, coding, testing, and improving is repeated whenever a program grows or its requirements change. Good programming is not just typing code; it is solving a problem carefully and checking that the solution works.";

exports.getLearningPath = async (req, res) => {
    try {
        const paths = await LearningPath.find().populate('words');
        if (paths.length > 0) {
            // Older seeded paths contain only a short preview. Supply the complete lesson
            // in the API response without changing or deleting any stored database data.
            const normalizedPaths = paths.map(path => {
                const item = path.toObject();
                const readingStep = item.steps?.find(step => String(step.type || '').toLowerCase() === 'reading')
                    || item.steps?.[0];
                if (readingStep && (!readingStep.content || readingStep.content.trim().length < 450)) {
                    readingStep.content = DEFAULT_READING_CONTENT;
                }
                return item;
            });
            return res.status(200).json(normalizedPaths);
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
                { _id: 'default-reading', title: 'Reading', type: 'Reading', xpReward: 30, content: DEFAULT_READING_CONTENT },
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
