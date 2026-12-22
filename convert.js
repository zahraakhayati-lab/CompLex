const fs = require('fs');

try {
    // ۱. خواندن فایل اصلی
    const rawData = JSON.parse(fs.readFileSync('./wordsData.json', 'utf-8'));

    // ۲. تبدیل و فیلتر کردن
    const formattedWords = rawData
        .filter(item => item.term && item.term.trim() !== "")
        .map(item => {
            return {
                englishWord: item.term.trim(),
                definition: (item.definitions && item.definitions.length > 0 && item.definitions[0].trim() !== "")
                            ? item.definitions[0].trim()
                            : "A computer science term.",
                example: `This is an example sentence using the word ${item.term}.`,
                category: "Computer Science",
                difficulty: "Intermediate"
            };
        });

    // ۳. ذخیره در یک فایل جدید (برای اینکه فایل اصلی خراب نشه)
    fs.writeFileSync('./wordsReady.json', JSON.stringify(formattedWords, null, 2));
    console.log(`✅ تبدیل با موفقیت انجام شد. ${formattedWords.length} کلمه معتبر در فایل wordsReady.json آماده شد.`);

} catch (error) {
    console.error("❌ خطا در خواندن فایل JSON.");
    console.error("جزئیات خطا:", error.message);
}