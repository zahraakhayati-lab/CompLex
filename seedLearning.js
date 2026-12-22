const mongoose = require('mongoose');
const LearningPath = require('./models/LearningPath');
const Word = require('./models/Word');

const MONGO_URI = 'mongodb+srv://donyagh2580_db_user:Dxnyx20042005@cluster0.jcbb3wa.mongodb.net/CompLexDB?retryWrites=true&w=majority';

const seedLearning = async () => {
    try {
        await mongoose.connect(MONGO_URI);
        console.log('✅ به دیتابیس وصل شدیم.');

        // پیدا کردن چند لغت برای استفاده در مسیر
        const words = await Word.find().limit(4);
        if (words.length === 0) {
            console.log('❌ ابتدا باید اسکریپت seed.js را اجرا کنید تا لغات وارد شوند.');
            process.exit();
        }

        // پاک کردن مسیرهای قبلی
        await LearningPath.deleteMany();
        console.log('🗑️ مسیرهای قبلی پاک شدند.');

        // ساخت مسیر جدید
        const newPath = new LearningPath({
            title: "The Programming Process",
            description: "Learn how a program is built step by step.",
            category: "Programming",
            words: words.map(w => w._id), // گرفتن آیدی لغات
            steps: [
                {
                    title: "Reading",
                    type: "Reading",
                    xpReward: 30,
                    content: "Every program starts with a problem, not with code. Before writing anything, a developer decides what the input is, meaning the data that goes in, and what the output should be, meaning the result that comes out. Next comes the plan. The developer breaks the problem into small steps, and that list of steps is called an algorithm.",
                    quiz: []
                },
                {
                    title: "Word Practice",
                    type: "Practice",
                    xpReward: 30,
                    content: "Practice your words."
                },
                {
                    title: "Review",
                    type: "Review",
                    xpReward: 30
                },
                {
                    title: "Reading Quiz",
                    type: "Quiz",
                    xpReward: 50,
                    quiz: [
                        {
                            question: "What is the first step of the whole process?",
                            options: ["Writing code", "Answering questions about input and output", "Debugging"],
                            correctAnswer: "Answering questions about input and output"
                        },
                        {
                            question: "What is an algorithm?",
                            options: ["A type of computer", "A list of steps to solve a problem", "A programming language"],
                            correctAnswer: "A list of steps to solve a problem"
                        }
                    ]
                }
            ]
        });

        await newPath.save();
        console.log('🌱 مسیر یادگیری تستی با موفقیت اضافه شد!');
        process.exit();

    } catch (error) {
        console.error('❌ خطا:', error.message);
        process.exit(1);
    }
};

seedLearning();