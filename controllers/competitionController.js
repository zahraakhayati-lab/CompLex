const User = require('../models/User');
const CompetitionQuestion = require('../models/CompetitionQuestion');

// ۱. دریافت سوالات مسابقه (به صورت تصادفی)
exports.getCompetitionQuestions = async (req, res) => {
    try {
        // گرفتن ۱۰ سوال تصادفی از دیتابیس
        const questions = await CompetitionQuestion.aggregate([
            { $sample: { size: 10 } }
        ]);
        
        if (questions.length === 0) {
            return res.status(404).json({ message: 'سوالی برای مسابقه وجود ندارد' });
        }

        res.status(200).json(questions);
    } catch (err) {
        res.status(500).json({ message: 'خطا در سرور', error: err.message });
    }
};

// ۲. ثبت نتیجه مسابقه و ذخیره رکورد
exports.submitCompetitionResult = async (req, res) => {
    try {
        const { userId, score, xpEarned } = req.body;

        const user = await User.findById(userId);
        if (!user) return res.status(404).json({ message: 'کاربر پیدا نشد' });

        // اگر امتیاز جدید از رکورد قبلی بیشتر بود، رکورد رو آپدیت کن
        let isNewBest = false;
        if (score > user.bestCompetitionScore) {
            user.bestCompetitionScore = score;
            isNewBest = true;
        }
        if (xpEarned) {
            user.xp += xpEarned;
            // منطق Level Up
            while (user.xp >= 100) {
                user.level += 1;
                user.xp -= 100;
            }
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