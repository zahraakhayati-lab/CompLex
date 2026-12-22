require('dotenv').config();
const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
const dictionaryRoutes = require('./routes/dictionaryRoutes');
// ایمپورت روت‌ها
const authRoutes = require('./routes/authRoutes');
const wordRoutes = require('./routes/wordRoutes');
const learningRoutes = require('./routes/learningRoutes');

// ایمپورت مدل و تابع Seed
const Word = require('./models/Word');
const seedDatabase = require('./seed');
const DictionaryWord = require('./models/DictionaryWord');
const seedDictionary = require('./seedDictionary');

const app = express();

// میدل‌ورها
app.use(cors());
app.use(express.json());

// میدل‌ور لاگ‌گیری (از نسخه سرور)
app.use((req, res, next) => {
    console.log('➡️', req.method, req.url);
    res.on('finish', () => console.log('✅', res.statusCode, req.url));
    next();
});

// روت‌ها
app.use('/api/auth', authRoutes);
app.use('/api/words', wordRoutes);
app.use('/api/learning', learningRoutes);
app.use('/api/dictionary', dictionaryRoutes);

app.get('/', (req, res) => {
    res.status(200).json({ message: "Server and database are ready" });
});

const PORT = 3000;

// تابع راه‌اندازی سرور
const startServer = async () => {
    try {
        // ۱. اتصال به دیتابیس
        await mongoose.connect(process.env.MONGO_URI);
        console.log('✅ Connected to MongoDB');

        // ۲. چک کردن اینکه دیتابیس کلمات خالیه یا نه
        const wordCount = await Word.countDocuments();

        if (wordCount === 0) {
            console.log("⚠️ Database is empty. Running seed script...");
            await seedDatabase(); // اجرای Seed
        } else {
            console.log(`📊 Database already has ${wordCount} words. Skipping seed.`);
        }

        // ۳. چک کردن دیتابیس دیکشنری
        const dictionaryCount = await DictionaryWord.countDocuments();

        if (dictionaryCount === 0) {
            console.log("⚠️ Dictionary is empty. Running dictionary seed...");
            await seedDictionary();
        } else {
            console.log(`📚 Dictionary already has ${dictionaryCount} words. Skipping seed.`);
        }

        // ۴. استارت زدن سرور
        app.listen(PORT, '0.0.0.0', (err) => {
            if (err) {
                console.error("Server startup error:", err);
            } else {
                console.log(`🚀 Server is running on port ${PORT}`);
            }
        });

    } catch (error) {
        console.error("❌ Failed to start server:", error.message);
        process.exit(1);
    }
};

// اجرای برنامه
startServer();