const User = require('../models/User');
const CompetitionQuestion = require('../models/CompetitionQuestion');

const fallbackQuestions = [
    { _id: 'fallback-q1', question: "Which word means 'Repeats a task'?", options: ["bug", "loop", "input", "compiler"], correctAnswer: "loop" },
    { _id: 'fallback-q2', question: "Which word means 'A mistake in the code'?", options: ["function", "variable", "bug", "loop"], correctAnswer: "bug" },
    { _id: 'fallback-q3', question: "Which word means 'Stores a value'?", options: ["variable", "compiler", "input", "algorithm"], correctAnswer: "variable" },
    { _id: 'fallback-q4', question: "Which word means 'A reusable block of code'?", options: ["loop", "input", "bug", "function"], correctAnswer: "function" },
    { _id: 'fallback-q5', question: "Which word means 'Translates code for the computer'?", options: ["compiler", "loop", "variable", "function"], correctAnswer: "compiler" },
    { _id: 'fallback-q6', question: "Which word means 'Data going into a program'?", options: ["bug", "input", "loop", "compiler"], correctAnswer: "input" },
    { _id: 'fallback-q7', question: "What is a list of steps that solves a problem?", options: ["variable", "algorithm", "loop", "bug"], correctAnswer: "algorithm" },
    { _id: 'fallback-q8', question: "Finding and fixing mistakes is called…", options: ["compiling", "debugging", "looping", "planning"], correctAnswer: "debugging" }
];

exports.getCompetitionQuestions = async (req, res) => {
    try {
        const questions = await CompetitionQuestion.aggregate([{ $sample: { size: 10 } }]);
        return res.status(200).json(questions.length ? questions : fallbackQuestions);
    } catch (err) {
        console.error('Competition questions fallback:', err.message);
        return res.status(200).json(fallbackQuestions);
    }
};

exports.submitCompetitionResult = async (req, res) => {
    try {
        const { userId, score, xpEarned } = req.body;
        const user = await User.findById(userId);
        if (!user) return res.status(404).json({ message: 'کاربر پیدا نشد' });

        let isNewBest = false;
        if (score > (user.bestCompetitionScore || 0)) {
            user.bestCompetitionScore = score;
            isNewBest = true;
        }

        if (xpEarned) {
            user.xp = (user.xp || 0) + xpEarned;
            user.level = Math.max(1, Math.floor(user.xp / 100) + 1);
        }

        await user.save();

        res.status(200).json({
            message: 'نتیجه مسابقه ثبت شد',
            isNewBest,
            bestScore: user.bestCompetitionScore,
            totalXp: user.xp,
            level: user.level
        });
    } catch (err) {
        res.status(500).json({ message: 'خطا در سرور', error: err.message });
    }
};
