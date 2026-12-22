const mongoose = require("mongoose");
const fs = require("fs");
const path = require("path");
require("dotenv").config();

// ایمپورت مدل Word
const Word = require("./models/Word");

// خواندن فایل JSON آماده شده (تغییر مهم: wordsReady.json)
const wordsData = JSON.parse(
  fs.readFileSync(path.join(__dirname, "wordsReady.json"), "utf-8")
);

const runManualSeed = async () => {
  try {
    // اتصال به دیتابیس
    await mongoose.connect(process.env.MONGO_URI);
    console.log("✅ اتصال به دیتابیس MongoDB Atlas برقرار شد");

    // پاک کردن کلمات قبلی
    await Word.deleteMany({});
    console.log("🗑️ کلمات قبلی پاک شدند");

    // درج کلمات جدید
    const insertedWords = await Word.insertMany(wordsData);
    console.log(`🌱 تعداد ${insertedWords.length} کلمه جدید با موفقیت درج شد`);

    // قطع اتصال
    await mongoose.disconnect();
    console.log("🔌 اتصال به دیتابیس قطع شد");
    process.exit(0);
  } catch (error) {
    console.error("❌ خطا در پر کردن دیتابیس:", error.message);
    process.exit(1);
  }
};

// اجرای تابع
runManualSeed();