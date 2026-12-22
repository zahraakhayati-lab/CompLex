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

const seedDatabase = async () => {
  try {
    // اتصال به دیتابیس (اگر قبلاً متصل نشده باشد)
    if (mongoose.connection.readyState === 0) {
      await mongoose.connect(process.env.MONGO_URI);
      console.log("✅ اتصال به دیتابیس MongoDB Atlas برقرار شد");
    }

    // پاک کردن کلمات قبلی
    await Word.deleteMany({});
    console.log("🗑️ کلمات قبلی پاک شدند");

    // درج کلمات جدید
    const insertedWords = await Word.insertMany(wordsData);
    console.log(`🌱 تعداد ${insertedWords.length} کلمه جدید با موفقیت درج شد`);

    return insertedWords;
  } catch (error) {
    console.error("❌ خطا در پر کردن دیتابیس:", error.message);
    throw error;
  }
};

// اجرای مستقیم اسکریپت (اگر از خط فرمان اجرا شود)
if (require.main === module) {
  (async () => {
    try {
      await seedDatabase();
      await mongoose.disconnect();
      console.log("🔌 اتصال به دیتابیس قطع شد");
      process.exit(0);
    } catch (error) {
      process.exit(1);
    }
  })();
}

module.exports = seedDatabase;